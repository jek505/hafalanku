package com.hafalanku.app

import com.hafalanku.app.data.model.DataSurah
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class DataSurahTest {

    @Test
    fun jumlahSurahHarus114DanTotalAyat6236() {
        assertEquals(114, DataSurah.semua.size)
        assertEquals(6236, DataSurah.semua.sumOf { it.jumlahAyat })
    }

    @Test
    fun cariDariNomorValidDanTidakValid() {
        val fatihah = DataSurah.dariNomor(1)
        assertNotNull(fatihah)
        assertEquals("Al-Fatihah", fatihah?.nama)
        assertEquals(7, fatihah?.jumlahAyat)
        assertNull(DataSurah.dariNomor(0))
        assertNull(DataSurah.dariNomor(115))
    }

    @Test
    fun cariDariTeksDenganBerbagaiFormat() {
        assertEquals(78, DataSurah.dariTeks("78. An-Naba'")?.nomor)
        assertEquals(78, DataSurah.dariTeks("78")?.nomor)
        assertEquals(78, DataSurah.dariTeks("An-Naba'")?.nomor)
        assertEquals(78, DataSurah.dariTeks("annaba")?.nomor)
        assertNull(DataSurah.dariTeks("Surah Tidak Ada"))
    }

    @Test
    fun juzSesuaiSurahDanAyat() {
        assertEquals(listOf(1), DataSurah.daftarJuzUntukSurah(1))
        assertEquals(listOf(1, 2, 3), DataSurah.daftarJuzUntukSurah(2))
        assertEquals(listOf(1), DataSurah.daftarJuzUntukSurah(2, 1, 20))
        assertEquals(listOf(2), DataSurah.daftarJuzUntukSurah(2, 142, 200))
        assertEquals(listOf(30), DataSurah.daftarJuzUntukSurah(78))
    }
}
