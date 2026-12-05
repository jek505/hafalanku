package com.hafalanku.app.data.repository

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.hafalanku.app.R
import com.hafalanku.app.data.model.Setoran
import com.hafalanku.app.data.model.StatusKelancaran
import com.hafalanku.app.utils.FirebaseErrorMapper
import com.hafalanku.app.utils.Resource
import com.hafalanku.app.utils.TanggalUtil
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Date

/**
 * Semua operasi data setoran ke Firestore (ketentuan 3.2).
 *
 * Firestore punya cache offline bawaan: data tetap tampil dan bisa
 * ditambah walau tanpa internet, lalu tersinkron otomatis saat online.
 */
class SetoranRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    private val koleksi = db.collection(COLLECTION_SETORAN)

    /**
     * READ: memantau daftar setoran milik pengguna secara real-time.
     * Setiap ada data ditambah, diubah, atau dihapus, daftar ikut berubah.
     */
    fun pantauSetoran(): Flow<Resource<List<Setoran>>> = callbackFlow {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            trySend(Resource.Error(R.string.error_sesi_habis))
            awaitClose { }
            return@callbackFlow
        }

        trySend(Resource.Loading)

        // Hanya ambil data milik pengguna yang sedang login.
        // Pengurutan dilakukan di aplikasi agar tidak perlu membuat index Firestore.
        val listener = koleksi
            .whereEqualTo(Setoran.FIELD_USER_ID, uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(FirebaseErrorMapper.map(error)))
                    return@addSnapshotListener
                }
                val daftar = snapshot?.toObjects(Setoran::class.java).orEmpty()
                    .sortedByDescending { it.tanggalSetoran }
                trySend(Resource.Success(daftar))
            }

        // Lepas listener saat layar ditutup agar tidak boros baterai dan kuota
        awaitClose { listener.remove() }
    }

    /**
     * READ satu data secara real-time, dipakai halaman detail (Minggu 3).
     * Setelah data diedit, halaman detail otomatis ikut berubah.
     */
    fun pantauSatu(id: String): Flow<Resource<Setoran>> = callbackFlow {
        trySend(Resource.Loading)

        val listener = koleksi.document(id).addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(Resource.Error(FirebaseErrorMapper.map(error)))
                return@addSnapshotListener
            }
            val setoran = snapshot?.takeIf { it.exists() }?.toObject(Setoran::class.java)
            trySend(
                if (setoran != null) Resource.Success(setoran)
                else Resource.Error(R.string.error_setoran_tidak_ada)
            )
        }

        awaitClose { listener.remove() }
    }

    /** READ satu data sekali ambil, dipakai saat membuka form edit */
    suspend fun ambilSetoran(id: String): Resource<Setoran> = try {
        val dokumen = koleksi.document(id).get().await()
        val setoran = dokumen.toObject(Setoran::class.java)
        if (setoran == null) Resource.Error(R.string.error_setoran_tidak_ada)
        else Resource.Success(setoran)
    } catch (e: Exception) {
        Resource.Error(FirebaseErrorMapper.map(e))
    }

    /**
     * Mengambil hafalan yang jadwal murajaahnya sudah tiba (sampai batas waktu).
     * Dipakai oleh pengingat notifikasi yang berjalan di latar belakang.
     * Jika offline, Firestore otomatis memakai data cache.
     */
    suspend fun ambilJatuhTempo(batas: Date): Resource<List<Setoran>> {
        val uid = auth.currentUser?.uid ?: return Resource.Error(R.string.error_sesi_habis)
        return try {
            val snapshot = koleksi.whereEqualTo(Setoran.FIELD_USER_ID, uid).get().await()
            val daftar = snapshot.toObjects(Setoran::class.java)
                .filter { setoran ->
                    setoran.isTerverifikasi &&
                        setoran.jadwalMurajaah?.toDate()?.let { !it.after(batas) } == true
                }
                .sortedBy { it.jadwalMurajaah }
            Resource.Success(daftar)
        } catch (e: Exception) {
            Resource.Error(FirebaseErrorMapper.map(e))
        }
    }

    /**
     * CREATE (id kosong) atau UPDATE (id sudah ada).
     *
     * Hasil Success(true)  = sudah tersimpan di server.
     * Hasil Success(false) = tersimpan di perangkat dulu karena offline,
     *                        nanti tersinkron otomatis saat online.
     */
    suspend fun simpan(setoran: Setoran): Resource<Boolean> {
        val uid = auth.currentUser?.uid ?: return Resource.Error(R.string.error_sesi_habis)
        val dokumen = if (setoran.id.isBlank()) koleksi.document() else koleksi.document(setoran.id)

        return try {
            val tersinkron = withTimeoutOrNull(BATAS_TUNGGU_MS) {
                dokumen.set(setoran.copy(userId = uid)).await()
                true
            } ?: false
            Resource.Success(tersinkron)
        } catch (e: Exception) {
            Resource.Error(FirebaseErrorMapper.map(e))
        }
    }

    /**
     * UPDATE khusus: menandai hafalan sudah dimurajaah hari ini (Minggu 3).
     * Status diperbarui sesuai kelancaran terbaru, lalu jadwal berikutnya dihitung ulang.
     */
    suspend fun selesaiMurajaah(setoran: Setoran, statusBaru: StatusKelancaran): Resource<Boolean> {
        val sekarang = Date()
        val murajaahKe = setoran.jumlahMurajaah + 1
        val jadwalBaru = statusBaru.jadwalSetelahMurajaah(TanggalUtil.awalHari(sekarang), murajaahKe)

        val diperbarui = setoran.copy(
            status = statusBaru.name,
            jumlahMurajaah = murajaahKe,
            terakhirMurajaah = Timestamp(sekarang),
            jadwalMurajaah = Timestamp(jadwalBaru)
        )
        return simpan(diperbarui)
    }

    /** DELETE, dengan pola yang sama seperti simpan() */
    suspend fun hapus(id: String): Resource<Boolean> = try {
        val tersinkron = withTimeoutOrNull(BATAS_TUNGGU_MS) {
            koleksi.document(id).delete().await()
            true
        } ?: false
        Resource.Success(tersinkron)
    } catch (e: Exception) {
        Resource.Error(FirebaseErrorMapper.map(e))
    }

    companion object {
        const val COLLECTION_SETORAN = "setoran"
        private const val BATAS_TUNGGU_MS = 5_000L
    }
}
