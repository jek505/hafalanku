package com.hafalanku.app.data.model

import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import com.hafalanku.app.R
import java.util.Calendar
import java.util.Date

/**
 * Tingkat kelancaran hafalan.
 * intervalHari menentukan kapan murajaah berikutnya:
 * makin kurang lancar, makin cepat harus diulang.
 */
enum class StatusKelancaran(
    @StringRes val label: Int,
    @ColorRes val warna: Int,
    @ColorRes val warnaLatar: Int,
    val intervalHari: Int
) {
    LANCAR(R.string.status_lancar, R.color.status_lancar, R.color.status_lancar_latar, 7),
    KURANG_LANCAR(R.string.status_kurang_lancar, R.color.status_kurang, R.color.status_kurang_latar, 3),
    ULANG(R.string.status_ulang, R.color.status_ulang, R.color.status_ulang_latar, 1);

    /** Jadwal pertama setelah setoran = tanggal setoran + intervalHari */
    fun hitungJadwalMurajaah(tanggalSetoran: Date): Date =
        tambahHari(tanggalSetoran, intervalHari)

    /**
     * Jarak murajaah berikutnya setelah murajaah ke-n (pengulangan berjarak).
     * Hafalan yang terus lancar jaraknya makin panjang: 7, 14, 21, lalu 28 hari.
     * Yang kurang lancar atau perlu diulang tetap dijadwalkan dekat.
     */
    fun intervalSetelahMurajaah(murajaahKe: Int): Int =
        if (this == LANCAR) intervalHari * murajaahKe.coerceIn(1, 4) else intervalHari

    fun jadwalSetelahMurajaah(tanggal: Date, murajaahKe: Int): Date =
        tambahHari(tanggal, intervalSetelahMurajaah(murajaahKe))

    private fun tambahHari(tanggal: Date, hari: Int): Date =
        Calendar.getInstance().apply {
            time = tanggal
            add(Calendar.DAY_OF_YEAR, hari)
        }.time

    companion object {
        fun dariNama(nama: String): StatusKelancaran =
            entries.firstOrNull { it.name == nama } ?: LANCAR
    }
}
