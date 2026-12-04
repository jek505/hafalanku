package com.hafalanku.app

import com.hafalanku.app.data.model.Setoran
import com.hafalanku.app.data.model.StatusKelancaran
import com.hafalanku.app.utils.SetoranFilter
import org.junit.Assert.assertEquals
import org.junit.Test

class SetoranFilterTest {

    private val contohDaftar = listOf(
        Setoran(id = "1", nomorSurah = 78, surah = "An-Naba'", ayatAwal = 1, ayatAkhir = 20, juz = 30, status = StatusKelancaran.LANCAR.name, catatan = "Setoran pagi"),
        Setoran(id = "2", nomorSurah = 67, surah = "Al-Mulk", ayatAwal = 1, ayatAkhir = 15, juz = 29, status = StatusKelancaran.KURANG_LANCAR.name, catatan = "Perhatikan tajwid"),
        Setoran(id = "3", nomorSurah = 114, surah = "An-Nas", ayatAwal = 1, ayatAkhir = 6, juz = 30, status = StatusKelancaran.ULANG.name, catatan = "")
    )

    @Test
    fun cariBerdasarkanNamaSurahJuzDanFilterStatus() {
        assertEquals(3, SetoranFilter.terapkan(contohDaftar, "", null).size)
        assertEquals(1, SetoranFilter.terapkan(contohDaftar, "annaba", null).size)
        assertEquals(2, SetoranFilter.terapkan(contohDaftar, "juz 30", null).size)
        assertEquals(1, SetoranFilter.terapkan(contohDaftar, "juz 30", StatusKelancaran.LANCAR).size)
    }
}
