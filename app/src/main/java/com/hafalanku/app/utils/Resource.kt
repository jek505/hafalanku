package com.hafalanku.app.utils

import androidx.annotation.StringRes

/**
 * Pembungkus status sebuah proses (misalnya login).
 * UI cukup memeriksa status ini untuk menampilkan
 * loading state, hasil sukses, atau error state.
 */
sealed class Resource<out T> {
    object Loading : Resource<Nothing>()
    data class Success<T>(val data: T) : Resource<T>()
    data class Error(@StringRes val messageRes: Int) : Resource<Nothing>()
}
