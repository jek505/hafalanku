package com.hafalanku.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.hafalanku.app.data.model.StatusKelancaran
import com.hafalanku.app.data.repository.SetoranRepository
import com.hafalanku.app.utils.Event
import com.hafalanku.app.utils.Resource
import com.hafalanku.app.utils.SetoranFilter
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

/**
 * ViewModel halaman daftar setoran.
 *
 * Alurnya: data dari Firestore + kata kunci + filter status
 * digabung (combine) menjadi satu SetoranUiState.
 * Jadi setiap pengguna mengetik atau memilih filter,
 * hasil langsung berubah (ketentuan 3.3).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SetoranViewModel : ViewModel() {

    private val repository = SetoranRepository()

    private val pemicuMuatUlang = MutableStateFlow(0)
    private val _kataKunci = MutableStateFlow("")
    private val _filterStatus = MutableStateFlow<StatusKelancaran?>(null)

    val kataKunci: String get() = _kataKunci.value
    val filterStatus: StatusKelancaran? get() = _filterStatus.value

    private val sumberData = pemicuMuatUlang.flatMapLatest { repository.pantauSetoran() }

    val uiState: LiveData<SetoranUiState> =
        combine(sumberData, _kataKunci, _filterStatus) { hasil, kunci, status ->
            when (hasil) {
                is Resource.Loading -> SetoranUiState.Loading
                is Resource.Error -> SetoranUiState.Error(hasil.messageRes)
                is Resource.Success -> {
                    // Hafalan yang ditolak Admin tidak ditampilkan lagi di daftar santri
                    val semua = hasil.data.filter { !it.isDitolakAdmin }
                    val tersaring = SetoranFilter.terapkan(semua, kunci, status)
                    when {
                        semua.isEmpty() -> SetoranUiState.Kosong
                        tersaring.isEmpty() -> SetoranUiState.TidakDitemukan
                        else -> SetoranUiState.Data(tersaring)
                    }
                }
            }
        }.asLiveData()

    private val _hapusState = MutableLiveData<Event<Resource<Boolean>>>()
    val hapusState: LiveData<Event<Resource<Boolean>>> = _hapusState

    fun cari(kataKunci: String) {
        _kataKunci.value = kataKunci
    }

    fun setFilterStatus(status: StatusKelancaran?) {
        _filterStatus.value = status
    }

    fun muatUlang() {
        pemicuMuatUlang.value++
    }

    fun hapus(id: String) {
        viewModelScope.launch {
            _hapusState.value = Event(repository.hapus(id))
        }
    }
}
