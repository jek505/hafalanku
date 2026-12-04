package com.hafalanku.app.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.Exclude

/**
 * Model akun pengguna HafalanKu.
 * Mendukung peran "santri" (default) dan "admin" (pembimbing/ustadz).
 */
data class User(
    val uid: String = "",
    val nama: String = "",
    val email: String = "",
    val role: String = ROLE_SANTRI,
    val createdAt: Timestamp? = null
) {
    @get:Exclude
    val isAdmin: Boolean
        get() = role.equals(ROLE_ADMIN, ignoreCase = true)

    @get:Exclude
    val inisial: String
        get() {
            val bagian = nama.trim().split(" ").filter { it.isNotBlank() }
            return when {
                bagian.isEmpty() -> "H"
                bagian.size == 1 -> bagian[0].take(2).uppercase()
                else -> "${bagian[0].first()}${bagian[1].first()}".uppercase()
            }
        }

    companion object {
        const val ROLE_SANTRI = "santri"
        const val ROLE_ADMIN = "admin"
    }
}
