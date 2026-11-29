package com.hafalanku.app.data.model

import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import com.hafalanku.app.R

/** Pengelompokan hafalan di halaman Jadwal Murajaah */
enum class KategoriJadwal(
    @StringRes val judul: Int,
    @ColorRes val warna: Int
) {
    TERLAMBAT(R.string.kategori_terlambat, R.color.teks_terlambat),
    HARI_INI(R.string.kategori_hari_ini, R.color.teks_hari_ini),
    AKAN_DATANG(R.string.kategori_akan_datang, R.color.teks_akan_datang);

    companion object {
        /** selisihHari: negatif = sudah lewat, 0 = hari ini, positif = nanti */
        fun dariSelisih(selisihHari: Int): KategoriJadwal = when {
            selisihHari < 0 -> TERLAMBAT
            selisihHari == 0 -> HARI_INI
            else -> AKAN_DATANG
        }
    }
}
