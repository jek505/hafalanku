package com.hafalanku.app.utils

import com.hafalanku.app.data.model.DataSurah
import com.hafalanku.app.data.model.Setoran
import com.hafalanku.app.data.model.StatusKelancaran

/**
 * Logika pencarian dan filter (ketentuan 3.3).
 * Dipisah dari ViewModel agar mudah dibaca dan diuji.
 */
object SetoranFilter {

    fun terapkan(
        daftar: List<Setoran>,
        kataKunci: String,
        status: StatusKelancaran?
    ): List<Setoran> {
        val kunci = DataSurah.normalisasi(kataKunci)

        return daftar.filter { setoran ->
            val cocokStatus = status == null || setoran.statusKelancaran == status
            val cocokKunci = kunci.isEmpty() || cocokDenganKunci(setoran, kunci)
            cocokStatus && cocokKunci
        }
    }

    /**
     * Kata kunci dicocokkan ke nama surah, juz, dan catatan.
     * Contoh yang cocok: "naba", "an-naba", "juz 30", "30".
     */
    private fun cocokDenganKunci(setoran: Setoran, kunci: String): Boolean {
        val namaSurah = DataSurah.normalisasi(setoran.surah)
        val juz = setoran.juz.toString()
        val catatan = DataSurah.normalisasi(setoran.catatan)

        return namaSurah.contains(kunci) ||
            kunci == juz ||
            kunci == "juz$juz" ||
            catatan.contains(kunci)
    }
}
