package com.hafalanku.app.notifikasi

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.hafalanku.app.R
import com.hafalanku.app.ui.main.MainActivity

/**
 * Membuat channel dan menampilkan notifikasi pengingat murajaah
 * (ketentuan 3.5: integrasi fitur perangkat - notifikasi lokal terjadwal).
 */
object NotifikasiHelper {

    private const val CHANNEL_ID = "pengingat_murajaah"
    private const val ID_NOTIFIKASI = 1001

    /**
     * Android 13 ke atas wajib meminta izin notifikasi saat aplikasi berjalan.
     * Android 12 ke bawah otomatis diizinkan.
     */
    fun izinDiberikan(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    /** Android 8 ke atas mewajibkan channel sebelum notifikasi bisa tampil */
    private fun buatChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.channel_nama),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.channel_deskripsi)
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    @SuppressLint("MissingPermission") // izin sudah dicek lewat izinDiberikan()
    fun tampilkan(context: Context, judul: String, isi: String, rincian: String = isi) {
        if (!izinDiberikan(context)) return // izin ditolak: diam saja, aplikasi tetap normal
        buatChannel(context)

        // Saat notifikasi diketuk, buka aplikasi langsung di tab Murajaah
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra(MainActivity.EXTRA_BUKA_TAB, MainActivity.TAB_MURAJAAH)
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notifikasi = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notifikasi)
            .setColor(ContextCompat.getColor(context, R.color.emerald_primary))
            .setContentTitle(judul)
            .setContentText(isi)
            .setStyle(NotificationCompat.BigTextStyle().bigText(rincian))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        NotificationManagerCompat.from(context).notify(ID_NOTIFIKASI, notifikasi)
    }
}
