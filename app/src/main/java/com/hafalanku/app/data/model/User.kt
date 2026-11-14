package com.hafalanku.app.data.model

/**
 * Model data pengguna yang disimpan di koleksi Firestore "users".
 * Nilai default wajib ada agar Firestore bisa membuat objek ini
 * secara otomatis saat membaca data (butuh constructor tanpa parameter).
 */
data class User(
    val uid: String = "",
    val nama: String = "",
    val email: String = ""
)
