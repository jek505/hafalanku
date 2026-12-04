package com.hafalanku.app.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.hafalanku.app.data.model.Setoran
import com.hafalanku.app.data.model.User
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * State mandiri untuk layar Admin (Loading, Success, Error).
 */
sealed class AdminState<out T> {
    object Loading : AdminState<Nothing>()
    data class Success<T>(val data: T) : AdminState<T>()
    data class Error(val pesan: String) : AdminState<Nothing>()
}

/**
 * Repository khusus peran Admin (Pembimbing/Ustadz) untuk mengecek daftar santri
 * dan memantau seluruh catatan setoran hafalan santri secara real-time.
 */
class AdminRepository {

    private val firestore = FirebaseFirestore.getInstance()

    /** Mengambil role akun yang sedang login (default "santri") */
    suspend fun ambilRolePengguna(uid: String): String {
        return try {
            val doc = firestore.collection("users").document(uid).get().await()
            doc.getString("role") ?: User.ROLE_SANTRI
        } catch (e: Exception) {
            User.ROLE_SANTRI
        }
    }

    /** Memantau seluruh akun berstatus santri secara real-time (toleran terhadap dokumen lama tanpa field role) */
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
                    ?.sortedBy { it.nama.lowercase() }
                    .orEmpty()
                trySend(AdminState.Success(daftar))
            }
        awaitClose { listener.remove() }
    }

    /** Memantau seluruh setoran hafalan milik satu santri secara real-time */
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
                }?.sortedByDescending { it.tanggalSetoran?.toDate()?.time ?: 0L }.orEmpty()
                trySend(AdminState.Success(daftar))
            }
        awaitClose { listener.remove() }
    }
}
