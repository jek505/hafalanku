package com.hafalanku.app.notifikasi

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * Mengatur jadwal pengingat harian dengan WorkManager.
 *
 * Kenapa WorkManager? Jadwalnya tetap jalan walau aplikasi ditutup
 * atau HP di-restart, dan hemat baterai karena diatur oleh sistem.
 */
object PengingatScheduler {

    private const val NAMA_KERJA = "pengingat_murajaah_harian"

    /** Jadwalkan pengingat setiap hari pada jam:menit yang dipilih */
    fun jadwalkan(context: Context, jam: Int, menit: Int) {
        val permintaan = PeriodicWorkRequestBuilder<PengingatWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(hitungJeda(jam, menit), TimeUnit.MILLISECONDS)
            .build()

        // CANCEL_AND_REENQUEUE: jadwal lama diganti jika jam pengingat diubah
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            NAMA_KERJA,
            ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE,
            permintaan
        )
    }

    fun batalkan(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(NAMA_KERJA)
    }

    /** Jalankan sekali sekarang juga, untuk mengecek notifikasi berfungsi */
    fun kirimUji(context: Context) {
        val permintaan = OneTimeWorkRequestBuilder<PengingatWorker>()
            .setInputData(workDataOf(PengingatWorker.KUNCI_MODE_UJI to true))
            .build()
        WorkManager.getInstance(context).enqueue(permintaan)
    }

    /**
     * Berapa milidetik lagi sampai jam pengingat berikutnya.
     * Jika jamnya hari ini sudah lewat, dihitung ke besok.
     */
    private fun hitungJeda(jam: Int, menit: Int): Long {
        val sekarang = Calendar.getInstance()
        val target = (sekarang.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, jam)
            set(Calendar.MINUTE, menit)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (!after(sekarang)) add(Calendar.DAY_OF_YEAR, 1)
        }
        return target.timeInMillis - sekarang.timeInMillis
    }
}
