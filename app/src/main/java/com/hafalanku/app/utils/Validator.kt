package com.hafalanku.app.utils

import android.util.Patterns
import androidx.annotation.StringRes
import com.hafalanku.app.R

/**
 * Kumpulan aturan validasi form.
 * Setiap fungsi mengembalikan ID pesan error (dari strings.xml),
 * atau null jika input sudah valid.
 */
object Validator {

    const val MIN_PASSWORD = 6
    private const val MIN_NAMA = 3

    @StringRes
    fun nama(value: String): Int? = when {
        value.isBlank() -> R.string.error_nama_kosong
        value.trim().length < MIN_NAMA -> R.string.error_nama_pendek
        else -> null
    }

    @StringRes
    fun email(value: String): Int? = when {
        value.isBlank() -> R.string.error_email_kosong
        !Patterns.EMAIL_ADDRESS.matcher(value).matches() -> R.string.error_email_format
        else -> null
    }

    @StringRes
    fun password(value: String): Int? = when {
        value.isEmpty() -> R.string.error_password_kosong
        value.length < MIN_PASSWORD -> R.string.error_password_pendek
        else -> null
    }

    @StringRes
    fun konfirmasiPassword(password: String, konfirmasi: String): Int? = when {
        konfirmasi.isEmpty() -> R.string.error_konfirmasi_kosong
        password != konfirmasi -> R.string.error_konfirmasi_beda
        else -> null
    }
}
