package com.hafalanku.app.data.repository

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.hafalanku.app.data.model.Setoran
import com.hafalanku.app.data.model.StatusKelancaran
import com.hafalanku.app.data.model.User
import com.hafalanku.app.utils.JadwalUtil
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.Date

sealed class AdminState<out T> {
    object Loading : AdminState<Nothing>()
    data class Success<T>(val data: T) : AdminState<T>()
    data class Error(val message: String) : AdminState<Nothing>()
}

class AdminRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    /** Mengambil profil lengkap pengguna (role + statusAkun) */
    suspend fun ambilProfilPengguna(uid: String): User? {
        if (uid.isBlank()) return null
        return try {
            val doc = firestore.collection("users").document(uid).get().await()
            if (!doc.exists()) return null
            doc.toObject(User::class.java)?.copy(uid = doc.id)
        } catch (e: Exception) {
            null
        }
    }

    /** Dipertahankan agar kode lama yang memanggil ambilRolePengguna tetap berjalan */
    suspend fun ambilRolePengguna(uid: String): String {
        return ambilProfilPengguna(uid)?.role ?: User.ROLE_SANTRI
    }

    /** Memantau semua akun non-admin (termasuk akun lama tanpa kolom role) */
    fun pantauDaftarSantri(): Flow<AdminState<List<User>>> = callbackFlow {
        trySend(AdminState.Loading)
        val listener = firestore.collection("users")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(AdminState.Error(error.localizedMessage ?: "Gagal memuat daftar santri."))
                    return@addSnapshotListener
                }
                val daftar = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(User::class.java)?.copy(uid = doc.id)
                }?.filter { !it.isAdmin }
                    ?.sortedWith(
                        compareBy<User> {
                            when {
                                it.isMenunggu -> 0
                                it.isDisetujui -> 1
                                else -> 2
                            }
                        }.thenBy { it.nama.lowercase() }
                    )
                    .orEmpty()
                trySend(AdminState.Success(daftar))
            }
        awaitClose { listener.remove() }
    }

    /** Memantau jumlah setoran yang menunggu persetujuan per santri */
    fun pantauJumlahSetoranMenunggu(): Flow<Map<String, Int>> = callbackFlow {
        val listener = firestore.collection("setoran")
            .whereEqualTo("statusVerifikasi", Setoran.VERIFIKASI_MENUNGGU)
            .addSnapshotListener { snapshot, _ ->
                val hitungPerUser = snapshot?.documents
                    ?.mapNotNull { it.getString("userId") }
                    ?.groupingBy { it }
                    ?.eachCount()
                    .orEmpty()
                trySend(hitungPerUser)
            }
        awaitClose { listener.remove() }
    }

    /** Memantau seluruh setoran milik satu santri */
    fun pantauSetoranSantri(userId: String): Flow<AdminState<List<Setoran>>> = callbackFlow {
        trySend(AdminState.Loading)
        val listener = firestore.collection("setoran")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(AdminState.Error(error.localizedMessage ?: "Gagal memuat hafalan santri."))
                    return@addSnapshotListener
                }
                val daftar = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Setoran::class.java)?.copy(id = doc.id)
                }?.sortedWith(
                    compareBy<Setoran> {
                        when {
                            it.isMenungguVerifikasi -> 0
                            it.isTerverifikasi -> 1
                            else -> 2
                        }
                    }.thenByDescending { it.tanggalSetoran?.toDate()?.time ?: 0L }
                ).orEmpty()
                trySend(AdminState.Success(daftar))
            }
        awaitClose { listener.remove() }
    }

    /** 1. Menyetujui atau menolak akun santri (anti-spam) */
    suspend fun ubahStatusAkunSantri(uid: String, statusBaru: String): Result<Unit> {
        return try {
            firestore.collection("users").document(uid)
                .update("statusAkun", statusBaru)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** Membuat akun santri baru oleh Admin tanpa mengeluarkan sesi Admin */
    suspend fun tambahAkunSantri(
        context: Context,
        nama: String,
        email: String,
        password: String
    ): Result<Unit> {
        val appSekunder = FirebaseApp.getApps(context).firstOrNull { it.name == "AdminCreateUser" }
            ?: FirebaseApp.initializeApp(context, FirebaseApp.getInstance().options, "AdminCreateUser")
        val authSekunder = FirebaseAuth.getInstance(appSekunder)
        val firestoreSekunder = FirebaseFirestore.getInstance(appSekunder)

        return try {
            val result = authSekunder.createUserWithEmailAndPassword(email.trim(), password).await()
            val user = result.user ?: return Result.failure(IllegalStateException("Gagal membuat akun santri."))

            val profile = UserProfileChangeRequest.Builder()
                .setDisplayName(nama.trim())
                .build()
            user.updateProfile(profile).await()

            val data = hashMapOf(
                "uid" to user.uid,
                "nama" to nama.trim(),
                "email" to email.trim(),
                "role" to User.ROLE_SANTRI,
                "statusAkun" to User.STATUS_MENUNGGU,
                "createdAt" to FieldValue.serverTimestamp()
            )
            // Buat dokumen sebagai user baru (sesuai aturan Firestore), lalu setujui sebagai Admin
            firestoreSekunder.collection("users").document(user.uid).set(data).await()
            authSekunder.signOut()

            firestore.collection("users").document(user.uid)
                .update("statusAkun", User.STATUS_DISETUJUI)
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            authSekunder.signOut()
            Result.failure(e)
        }
    }

    /** Menghapus akun santri beserta seluruh data setorannya di Firestore */
    suspend fun hapusAkunSpam(uid: String): Result<Unit> {
        return try {
            val setoranSnap = firestore.collection("setoran")
                .whereEqualTo("userId", uid)
                .get()
                .await()

            val batch = firestore.batch()
            setoranSnap.documents.forEach { doc -> batch.delete(doc.reference) }
            batch.delete(firestore.collection("users").document(uid))
            batch.commit().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** 2. Mengirim tautan atur ulang kata sandi ke email santri lewat Firebase Auth */
    suspend fun kirimEmailResetPassword(email: String): Result<Unit> {
        if (email.isBlank()) return Result.failure(IllegalArgumentException("Email santri kosong."))
        return try {
            auth.sendPasswordResetEmail(email.trim()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** 3. Menyetujui setoran hafalan santri sekaligus menetapkan status kelancaran & jadwal murajaah */
    suspend fun setujuiSetoran(
        setoran: Setoran,
        statusFinal: StatusKelancaran,
        catatanPembimbing: String
    ): Result<Unit> {
        return try {
            val jadwalBaru = JadwalUtil.hitungJadwalAwal(Date(), statusFinal)
            val updateData = mapOf(
                "statusVerifikasi" to Setoran.VERIFIKASI_DISETUJUI,
                "status" to statusFinal.name,
                "catatanAdmin" to catatanPembimbing.trim(),
                "jadwalMurajaah" to Timestamp(jadwalBaru)
            )
            firestore.collection("setoran").document(setoran.id)
                .update(updateData)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** Menolak setoran palsu / belum sesuai */
    suspend fun tolakSetoran(setoranId: String, alasan: String): Result<Unit> {
        return try {
            val updateData = mapOf(
                "statusVerifikasi" to Setoran.VERIFIKASI_DITOLAK,
                "catatanAdmin" to alasan.trim().ifBlank { "Setoran belum sesuai / tidak valid." }
            )
            firestore.collection("setoran").document(setoranId)
                .update(updateData)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** Menghapus setoran palsu/spam secara permanen */
    suspend fun hapusSetoranPalsu(setoranId: String): Result<Unit> {
        return try {
            firestore.collection("setoran").document(setoranId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
