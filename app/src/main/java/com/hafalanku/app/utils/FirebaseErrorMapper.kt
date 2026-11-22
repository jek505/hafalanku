package com.hafalanku.app.utils

import androidx.annotation.StringRes
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestoreException
import com.hafalanku.app.R

/**
 * Mengubah error teknis dari Firebase menjadi pesan
 * yang mudah dipahami pengguna (ketentuan 3.1 dan 3.7).
 */
object FirebaseErrorMapper {

    @StringRes
    fun map(error: Throwable): Int = when (error) {
        is FirebaseNetworkException -> R.string.error_jaringan
        // WeakPassword harus dicek sebelum InvalidCredentials,
        // karena WeakPassword adalah turunan dari InvalidCredentials.
        is FirebaseAuthWeakPasswordException -> R.string.error_password_lemah
        is FirebaseAuthUserCollisionException -> R.string.error_email_terdaftar
        is FirebaseAuthInvalidUserException -> R.string.error_akun_tidak_ditemukan
        is FirebaseAuthInvalidCredentialsException -> R.string.error_login_salah
        is FirebaseTooManyRequestsException -> R.string.error_terlalu_banyak
        // Tambahan Minggu 2: error dari Firestore
        is FirebaseFirestoreException -> when (error.code) {
            FirebaseFirestoreException.Code.UNAVAILABLE,
            FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> R.string.error_jaringan
            FirebaseFirestoreException.Code.PERMISSION_DENIED,
            FirebaseFirestoreException.Code.UNAUTHENTICATED -> R.string.error_akses_ditolak
            else -> R.string.error_umum
        }
        else -> R.string.error_umum
    }
}
