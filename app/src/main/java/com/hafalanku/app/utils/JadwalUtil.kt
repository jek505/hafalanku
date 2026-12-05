package com.hafalanku.app.utils

import android.content.Context
import com.hafalanku.app.R
import com.hafalanku.app.data.model.StatusKelancaran
import java.util.Date

/** Teks waktu murajaah yang mudah dibaca, dipakai di daftar jadwal dan detail */
object JadwalUtil {

    /** Menghitung jadwal murajaah awal berdasarkan tanggal setoran dan status kelancaran */
    fun hitungJadwalAwal(tanggalSetoran: Date, status: StatusKelancaran): Date =
        status.hitungJadwalMurajaah(tanggalSetoran)

    /** Contoh: "Terlambat 2 hari", "Hari ini", "Besok", "5 hari lagi" */
    fun teksWaktu(context: Context, selisihHari: Int): String = when {
        selisihHari < 0 -> context.getString(R.string.waktu_terlambat, -selisihHari)
        selisihHari == 0 -> context.getString(R.string.waktu_hari_ini)
        selisihHari == 1 -> context.getString(R.string.waktu_besok)
        else -> context.getString(R.string.waktu_hari_lagi, selisihHari)
    }
}
