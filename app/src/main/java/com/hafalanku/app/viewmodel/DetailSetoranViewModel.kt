package com.hafalanku.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.hafalanku.app.data.model.Setoran
import com.hafalanku.app.data.model.StatusKelancaran
import com.hafalanku.app.data.repository.SetoranRepository
import com.hafalanku.app.utils.Event
import com.hafalanku.app.utils.Resource
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

/**
 * ViewModel halaman detail setoran.
 * Data dipantau real-time, jadi setelah diedit atau dimurajaah,
 * tampilan detail langsung berubah tanpa dimuat ulang.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class DetailSetoranViewModel : ViewModel() {

    private val repository = SetoranRepository()
    private val idSetoran = MutableStateFlow<String?>(null)

    val setoran: LiveData<Resource<Setoran>> = idSetoran
        .filterNotNull()
        .flatMapLatest { repository.pantauSatu(it) }
        .asLiveData()

    /** Penanda agar pesan "data tidak ditemukan" tidak muncul saat kita sendiri yang menghapus */
    var sedangMenghapus = false
        private set

    private val _sedangProses = MutableLiveData(false)
    val sedangProses: LiveData<Boolean> = _sedangProses

    private val _hapusState = MutableLiveData<Event<Resource<Boolean>>>()
    val hapusState: LiveData<Event<Resource<Boolean>>> = _hapusState

    private val _murajaahState = MutableLiveData<Event<Resource<Boolean>>>()
    val murajaahState: LiveData<Event<Resource<Boolean>>> = _murajaahState

    fun atur(id: String) {
        idSetoran.value = id
    }

    fun hapus(id: String) {
        sedangMenghapus = true
        _sedangProses.value = true
        viewModelScope.launch {
            val hasil = repository.hapus(id)
            if (hasil is Resource.Error) sedangMenghapus = false
            _hapusState.value = Event(hasil)
            _sedangProses.value = false
        }
    }

    fun selesaiMurajaah(setoran: Setoran, statusBaru: StatusKelancaran) {
        _sedangProses.value = true
        viewModelScope.launch {
            _murajaahState.value = Event(repository.selesaiMurajaah(setoran, statusBaru))
            _sedangProses.value = false
        }
    }
}
