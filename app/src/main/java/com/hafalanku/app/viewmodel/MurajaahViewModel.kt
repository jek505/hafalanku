package com.hafalanku.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.hafalanku.app.data.model.KategoriJadwal
import com.hafalanku.app.data.model.Setoran
import com.hafalanku.app.data.model.StatusKelancaran
import com.hafalanku.app.data.repository.SetoranRepository
import com.hafalanku.app.utils.Event
import com.hafalanku.app.utils.Resource
import com.hafalanku.app.utils.TanggalUtil
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.util.Date

/**
 * ViewModel halaman Jadwal Murajaah.
 * Mengelompokkan hafalan menjadi: Terlambat, Hari ini, dan Akan datang.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MurajaahViewModel : ViewModel() {

    private val repository = SetoranRepository()
    private val pemicuMuatUlang = MutableStateFlow(0)

    val uiState: LiveData<MurajaahUiState> = pemicuMuatUlang
        .flatMapLatest { repository.pantauSetoran() }
        .map { hasil ->
            when (hasil) {
                is Resource.Loading -> MurajaahUiState.Loading
                is Resource.Error -> MurajaahUiState.Error(hasil.messageRes)
                is Resource.Success -> {
                    val item = kelompokkan(hasil.data.filter { it.isTerverifikasi })
                    if (item.isEmpty()) MurajaahUiState.Kosong else MurajaahUiState.Data(item)
                }
            }
        }
        .asLiveData()

    private val _murajaahState = MutableLiveData<Event<Resource<Boolean>>>()
    val murajaahState: LiveData<Event<Resource<Boolean>>> = _murajaahState

    fun muatUlang() {
        pemicuMuatUlang.value++
    }

    fun selesaiMurajaah(setoran: Setoran, statusBaru: StatusKelancaran) {
        viewModelScope.launch {
            _murajaahState.value = Event(repository.selesaiMurajaah(setoran, statusBaru))
        }
    }

    /**
     * Urutkan dari jadwal paling awal, lalu sisipkan judul tiap kelompok.
     * Hasil: [Judul Terlambat, ..., Judul Hari ini, ..., Judul Akan datang, ...]
     */
    private fun kelompokkan(daftar: List<Setoran>): List<MurajaahItem> {
        val hariIni = Date()
        val hafalan = daftar
            .mapNotNull { setoran ->
                setoran.jadwalMurajaah?.toDate()?.let { jadwal ->
                    MurajaahItem.Hafalan(setoran, TanggalUtil.selisihHari(hariIni, jadwal))
                }
            }
            .sortedBy { it.selisihHari }

        return hafalan
            .groupBy { KategoriJadwal.dariSelisih(it.selisihHari) }
            .flatMap { (kategori, isi) -> listOf(MurajaahItem.Judul(kategori, isi.size)) + isi }
    }
}
