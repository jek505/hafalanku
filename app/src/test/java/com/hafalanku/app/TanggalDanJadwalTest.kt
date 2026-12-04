package com.hafalanku.app

import com.hafalanku.app.data.model.KategoriJadwal
import com.hafalanku.app.data.model.Setoran
import com.hafalanku.app.data.model.StatusKelancaran
import com.hafalanku.app.data.model.User
import com.hafalanku.app.utils.TanggalUtil
import com.hafalanku.app.viewmodel.ProfilViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class TanggalDanJadwalTest {

    private fun buatTanggal(tahun: Int, bulan: Int, hari: Int) =
        Calendar.getInstance().apply {
            clear()
            set(tahun, bulan - 1, hari)
        }.time

    @Test
    fun selisihHariDanKategoriJadwalSesuai() {
        val hariIni = buatTanggal(2026, 12, 4)
        val kemarin = buatTanggal(2026, 12, 3)
        val lusa = buatTanggal(2026, 12, 6)

        assertEquals(KategoriJadwal.TERLAMBAT, KategoriJadwal.dariSelisih(TanggalUtil.selisihHari(hariIni, kemarin)))
        assertEquals(KategoriJadwal.HARI_INI, KategoriJadwal.dariSelisih(TanggalUtil.selisihHari(hariIni, hariIni)))
        assertEquals(KategoriJadwal.AKAN_DATANG, KategoriJadwal.dariSelisih(TanggalUtil.selisihHari(hariIni, lusa)))
    }

    @Test
    fun peranUserDanInisialSesuai() {
        val santri = User(nama = "Abdul Muzakky", role = User.ROLE_SANTRI)
        val admin = User(nama = "Ustadz Ahmad", role = User.ROLE_ADMIN)

        assertFalse(santri.isAdmin)
        assertEquals("AM", santri.inisial)
        assertTrue(admin.isAdmin)
        assertEquals("UA", admin.inisial)
    }

    @Test
    fun statistikProfilMenghitungTotalAyatDanStatusLancar() {
        val daftar = listOf(
            Setoran(ayatAwal = 1, ayatAkhir = 10, status = StatusKelancaran.LANCAR.name),
            Setoran(ayatAwal = 5, ayatAkhir = 5, status = StatusKelancaran.ULANG.name)
        )
        val stat = ProfilViewModel.hitungStatistik(daftar)
        assertEquals(2, stat.totalSetoran)
        assertEquals(11, stat.totalAyat)
        assertEquals(1, stat.jumlahLancar)
    }
}
