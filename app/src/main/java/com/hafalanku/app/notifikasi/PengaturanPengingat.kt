package com.hafalanku.app.notifikasi

import android.content.Context

/**
 * Menyimpan pengaturan pengingat di perangkat (SharedPreferences):
 * aktif atau tidak, dan jam berapa notifikasi dikirim.
 */
class PengaturanPengingat(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(NAMA_FILE, Context.MODE_PRIVATE)

    var aktif: Boolean
        get() = prefs.getBoolean(KUNCI_AKTIF, false)
        set(nilai) = prefs.edit().putBoolean(KUNCI_AKTIF, nilai).apply()

    var jam: Int
        get() = prefs.getInt(KUNCI_JAM, JAM_DEFAULT)
        set(nilai) = prefs.edit().putInt(KUNCI_JAM, nilai).apply()

    var menit: Int
        get() = prefs.getInt(KUNCI_MENIT, MENIT_DEFAULT)
        set(nilai) = prefs.edit().putInt(KUNCI_MENIT, nilai).apply()

    companion object {
        private const val NAMA_FILE = "pengaturan_pengingat"
        private const val KUNCI_AKTIF = "aktif"
        private const val KUNCI_JAM = "jam"
        private const val KUNCI_MENIT = "menit"

        // Default 05.30, waktu yang umum dipakai untuk murajaah setelah Subuh
        private const val JAM_DEFAULT = 5
        private const val MENIT_DEFAULT = 30
    }
}
