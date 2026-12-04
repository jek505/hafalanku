package com.hafalanku.app

import com.hafalanku.app.data.model.StatusKelancaran
import com.hafalanku.app.utils.TanggalUtil
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class StatusKelancaranTest {

    private fun buatTanggal(tahun: Int, bulan: Int, hari: Int) =
        Calendar.getInstance().apply {
            clear()
            set(tahun, bulan - 1, hari)
        }.time

    @Test
    fun jadwalPertamaSesuaiIntervalMasingMasingStatus() {
        val awal = buatTanggal(2026, 12, 1)
        assertEquals(7, TanggalUtil.selisihHari(awal, StatusKelancaran.LANCAR.hitungJadwalMurajaah(awal)))
        assertEquals(3, TanggalUtil.selisihHari(awal, StatusKelancaran.KURANG_LANCAR.hitungJadwalMurajaah(awal)))
        assertEquals(1, TanggalUtil.selisihHari(awal, StatusKelancaran.ULANG.hitungJadwalMurajaah(awal)))
    }

    @Test
    fun pengulanganBerjarakUntukStatusLancarMeningkatHingga28Hari() {
        assertEquals(7, StatusKelancaran.LANCAR.intervalSetelahMurajaah(1))
        assertEquals(14, StatusKelancaran.LANCAR.intervalSetelahMurajaah(2))
        assertEquals(21, StatusKelancaran.LANCAR.intervalSetelahMurajaah(3))
        assertEquals(28, StatusKelancaran.LANCAR.intervalSetelahMurajaah(4))
        assertEquals(28, StatusKelancaran.LANCAR.intervalSetelahMurajaah(5))
    }
}
