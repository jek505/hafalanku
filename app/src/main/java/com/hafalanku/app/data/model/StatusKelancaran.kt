package com.hafalanku.app.data.model

import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import com.hafalanku.app.R
import java.util.Calendar
import java.util.Date

/**
 * Tingkat kelancaran hafalan saat disetor.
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

    /** Tanggal murajaah berikutnya = tanggal setoran + intervalHari */
    fun hitungJadwalMurajaah(tanggalSetoran: Date): Date {
        val kalender = Calendar.getInstance().apply {
            time = tanggalSetoran
            add(Calendar.DAY_OF_YEAR, intervalHari)
        }
        return kalender.time
    }

    companion object {
        fun dariNama(nama: String): StatusKelancaran =
            entries.firstOrNull { it.name == nama } ?: LANCAR
    }
}
