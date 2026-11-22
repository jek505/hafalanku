package com.hafalanku.app.utils

import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Bantuan format dan konversi tanggal.
 *
 * MaterialDatePicker bekerja dengan waktu UTC tengah malam,
 * sedangkan aplikasi menyimpan tanggal sesuai zona waktu HP (WIB).
 * Dua fungsi konversi di bawah mencegah tanggal bergeser satu hari.
 */
object TanggalUtil {

    private val localeIndonesia = Locale("id", "ID")

    fun format(date: Date?): String =
        if (date == null) "-"
        else SimpleDateFormat("d MMM yyyy", localeIndonesia).format(date)

    fun format(timestamp: Timestamp?): String = format(timestamp?.toDate())

    /** Dari pilihan date picker (UTC) ke tanggal lokal jam 00:00 */
    fun utcKeLokal(utcMillis: Long): Date {
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = utcMillis
        }
        return Calendar.getInstance().apply {
            clear()
            set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH))
        }.time
    }

    /** Dari tanggal lokal ke format yang dipahami date picker (UTC) */
    fun lokalKeUtc(date: Date): Long {
        val lokal = Calendar.getInstance().apply { time = date }
        return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(lokal.get(Calendar.YEAR), lokal.get(Calendar.MONTH), lokal.get(Calendar.DAY_OF_MONTH))
        }.timeInMillis
    }
}
