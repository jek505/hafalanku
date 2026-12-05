package com.hafalanku.app.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.Exclude

data class User(
    val uid: String = "",
    val nama: String = "",
    val email: String = "",
    val role: String = ROLE_SANTRI,
    val statusAkun: String = STATUS_DISETUJUI,
    val createdAt: Timestamp? = null
) {
    @get:Exclude
    val isAdmin: Boolean
        get() = role.equals(ROLE_ADMIN, ignoreCase = true)

    @get:Exclude
    val isDisetujui: Boolean
        get() = isAdmin || statusAkun.equals(STATUS_DISETUJUI, ignoreCase = true) || statusAkun.isBlank()

    @get:Exclude
    val isMenunggu: Boolean
        get() = !isAdmin && statusAkun.equals(STATUS_MENUNGGU, ignoreCase = true)

    @get:Exclude
    val isDitolak: Boolean
        get() = !isAdmin && statusAkun.equals(STATUS_DITOLAK, ignoreCase = true)

    @get:Exclude
    val inisial: String
        get() {
            val bagian = nama.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
            return when {
                bagian.isEmpty() -> "S"
                bagian.size == 1 -> bagian[0].take(2).uppercase()
                else -> "${bagian[0].first()}${bagian[1].first()}".uppercase()
            }
        }

    companion object {
        const val ROLE_SANTRI = "santri"
        const val ROLE_ADMIN = "admin"

        const val STATUS_MENUNGGU = "MENUNGGU"
        const val STATUS_DISETUJUI = "DISETUJUI"
        const val STATUS_DITOLAK = "DITOLAK"
    }
}
