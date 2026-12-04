package com.hafalanku.app.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.hafalanku.app.R
import com.hafalanku.app.utils.FirebaseErrorMapper
import com.hafalanku.app.utils.Resource
import kotlinx.coroutines.tasks.await

/**
 * Repository = satu-satunya pintu ke Firebase untuk urusan akun.
 * ViewModel dan Activity tidak memanggil Firebase secara langsung,
 * sehingga kode lebih rapi dan mudah diganti (pola MVVM).
 */
class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    val currentUser: FirebaseUser?
        get() = auth.currentUser

    /**
     * Firebase Auth otomatis menyimpan sesi di perangkat.
     * Jika currentUser tidak null, pengguna tidak perlu login ulang.
     */
    fun isLoggedIn(): Boolean = auth.currentUser != null

    suspend fun login(email: String, password: String): Resource<FirebaseUser> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val user = result.user ?: return Resource.Error(R.string.error_umum)
            Resource.Success(user)
        } catch (e: Exception) {
            Resource.Error(FirebaseErrorMapper.map(e))
        }
    }

    suspend fun register(nama: String, email: String, password: String): Resource<FirebaseUser> {
        return try {
            // 1. Buat akun di Firebase Authentication
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user ?: return Resource.Error(R.string.error_umum)

            // 2. Simpan nama sebagai displayName akun
            val profile = UserProfileChangeRequest.Builder()
                .setDisplayName(nama)
                .build()
            user.updateProfile(profile).await()

            // 3. Simpan data profil ke Firestore (koleksi "users").
            //    Dibuat tidak menggagalkan registrasi karena akun sudah terbuat.
            runCatching {
                val data = hashMapOf(
                    "uid" to user.uid,
                    "nama" to nama,
                    "email" to email,
                    "role" to com.hafalanku.app.data.model.User.ROLE_SANTRI,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                db.collection(COLLECTION_USERS).document(user.uid).set(data).await()
            }

            Resource.Success(user)
        } catch (e: Exception) {
            Resource.Error(FirebaseErrorMapper.map(e))
        }
    }

    fun logout() {
        auth.signOut()
    }

    companion object {
        const val COLLECTION_USERS = "users"
    }
}
