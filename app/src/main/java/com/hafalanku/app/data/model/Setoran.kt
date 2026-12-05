package com.hafalanku.app.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.ServerTimestamp

/**
 * Entitas utama aplikasi (ketentuan 3.2): satu catatan setoran hafalan.
 * Disimpan di koleksi Firestore "setoran".
 *
 * Memakai "var" dan nilai default karena Firestore membutuhkan
 * constructor kosong dan setter saat mengubah dokumen menjadi objek.
 */
data class Setoran(
    @DocumentId
    var id: String = "",
    var userId: String = "",
    var nomorSurah: Int = 0,
    var surah: String = "",
    var ayatAwal: Int = 0,
    var ayatAkhir: Int = 0,
    var juz: Int = 0,
    var tanggalSetoran: Timestamp? = null,
    var status: String = StatusKelancaran.LANCAR.name,
    var statusVerifikasi: String = VERIFIKASI_DISETUJUI,
    var catatanAdmin: String = "",
    var catatan: String = "",
    var jadwalMurajaah: Timestamp? = null,
    // Minggu 3: riwayat murajaah
    var jumlahMurajaah: Int = 0,
    var terakhirMurajaah: Timestamp? = null,
    @ServerTimestamp
    var createdAt: Timestamp? = null
) {
    /** Tidak disimpan ke Firestore, hanya bantuan untuk tampilan */
    @get:Exclude
    val statusKelancaran: StatusKelancaran
        get() = StatusKelancaran.dariNama(status)

    /** Contoh: "1–20", atau "5" jika hanya satu ayat */
    @get:Exclude
    val rentangAyat: String
        get() = if (ayatAwal == ayatAkhir) "$ayatAwal" else "$ayatAwal–$ayatAkhir"

    @get:Exclude
    val isTerverifikasi: Boolean
        get() = statusVerifikasi.equals(VERIFIKASI_DISETUJUI, ignoreCase = true) || statusVerifikasi.isBlank()

    @get:Exclude
    val isMenungguVerifikasi: Boolean
        get() = statusVerifikasi.equals(VERIFIKASI_MENUNGGU, ignoreCase = true)

    @get:Exclude
    val isDitolakAdmin: Boolean
        get() = statusVerifikasi.equals(VERIFIKASI_DITOLAK, ignoreCase = true)

    companion object {
        const val FIELD_USER_ID = "userId"
        const val VERIFIKASI_MENUNGGU = "MENUNGGU"
        const val VERIFIKASI_DISETUJUI = "DISETUJUI"
        const val VERIFIKASI_DITOLAK = "DITOLAK"
    }
}
