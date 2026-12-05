package com.hafalanku.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import com.hafalanku.app.data.model.Setoran
import com.hafalanku.app.data.model.StatusKelancaran
import com.hafalanku.app.data.repository.SetoranRepository
import com.hafalanku.app.utils.Resource
import com.hafalanku.app.utils.TanggalUtil
import kotlinx.coroutines.flow.map
import java.util.Date

/**
 * Ringkasan statistik hafalan pengguna untuk ditampilkan di halaman Profil & Admin (Minggu 4).
 */
data class StatistikHafalan(
    val totalSetoran: Int = 0,
    val totalAyat: Int = 0,
    val jumlahLancar: Int = 0,
    val perluMurajaah: Int = 0
)

class ProfilViewModel : ViewModel() {

    private val repository = SetoranRepository()

    val statistik: LiveData<StatistikHafalan> = repository.pantauSetoran()
        .map { hasil ->
            when (hasil) {
                is Resource.Success -> hitungStatistik(hasil.data.filter { it.isTerverifikasi })
                else -> StatistikHafalan()
            }
        }
        .asLiveData()

    companion object {
        fun hitungStatistik(daftar: List<Setoran>, hariIni: Date = Date()): StatistikHafalan {
            val totalSetoran = daftar.size
            val totalAyat = daftar.sumOf { (it.ayatAkhir - it.ayatAwal + 1).coerceAtLeast(0) }
            val jumlahLancar = daftar.count { it.statusKelancaran == StatusKelancaran.LANCAR }
            val perluMurajaah = daftar.count { setoran ->
                setoran.jadwalMurajaah?.toDate()?.let { jadwal ->
                    TanggalUtil.selisihHari(hariIni, jadwal) <= 0
                } == true
            }
            return StatistikHafalan(
                totalSetoran = totalSetoran,
                totalAyat = totalAyat,
                jumlahLancar = jumlahLancar,
                perluMurajaah = perluMurajaah
            )
        }
    }
}
