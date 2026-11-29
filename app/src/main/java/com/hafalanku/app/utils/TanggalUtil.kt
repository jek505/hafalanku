package com.hafalanku.app.utils

import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

/**
 * Bantuan format dan konversi tanggal.
 *
 * MaterialDatePicker bekerja dengan waktu UTC tengah malam,
 * sedangkan aplikasi menyimpan tanggal sesuai zona waktu HP (WIB).
 * Fungsi konversi di bawah mencegah tanggal bergeser satu hari.
 */
object TanggalUtil {

    private val localeIndonesia = Locale("id", "ID")
    private const val SATU_HARI_MS = 24 * 60 * 60 * 1000.0

    /** Contoh: "17 Nov 2026" */
    fun format(date: Date?): String =
        if (date == null) "-"
        else SimpleDateFormat("d MMM yyyy", localeIndonesia).format(date)

    fun format(timestamp: Timestamp?): String = format(timestamp?.toDate())

    /** Contoh: "Selasa, 17 November 2026" */
    fun formatPanjang(date: Date?): String =
        if (date == null) "-"
        else SimpleDateFormat("EEEE, d MMMM yyyy", localeIndonesia).format(date)

    /** Contoh: "05.30" */
    fun formatJam(jam: Int, menit: Int): String = String.format(Locale.US, "%02d.%02d", jam, menit)

    /** Jam 00:00 pada hari yang sama */
    fun awalHari(date: Date): Date =
        Calendar.getInstance().apply {
            time = date
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.time

    /** Jam 23:59:59 pada hari yang sama */
    fun akhirHari(date: Date): Date =
        Date(awalHari(date).time + SATU_HARI_MS.toLong() - 1)

    /** Selisih hari kalender. Contoh: hari ini ke lusa = 2, kemarin = -1 */
    fun selisihHari(dari: Date, ke: Date): Int =
        ((awalHari(ke).time - awalHari(dari).time) / SATU_HARI_MS).roundToInt()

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
