package com.hafalanku.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.material.datepicker.MaterialDatePicker
import com.hafalanku.app.data.model.Setoran
import com.hafalanku.app.data.model.StatusKelancaran
import com.hafalanku.app.data.repository.SetoranRepository
import com.hafalanku.app.utils.Event
import com.hafalanku.app.utils.Resource
import kotlinx.coroutines.launch
import java.util.Date

/**
 * ViewModel form tambah/edit setoran.
 * Menyimpan tanggal pilihan dan data asal agar tidak hilang saat layar diputar.
 */
class FormSetoranViewModel : ViewModel() {

    private val repository = SetoranRepository()

    /** Tanggal setoran dalam format date picker (UTC), default hari ini */
    var tanggalDipilihUtc: Long = MaterialDatePicker.todayInUtcMilliseconds()

    /** Data lama saat mode edit (dipakai agar createdAt tidak hilang) */
    var setoranAsal: Setoran? = null
        private set

    /** Penanda form edit sudah diisi, agar tidak diisi ulang saat rotasi */
    var formSudahDiisi = false

    private val _muatState = MutableLiveData<Resource<Setoran>>()
    val muatState: LiveData<Resource<Setoran>> = _muatState

    private val _simpanState = MutableLiveData<Event<Resource<Boolean>>>()
    val simpanState: LiveData<Event<Resource<Boolean>>> = _simpanState

    private val _hapusState = MutableLiveData<Event<Resource<Boolean>>>()
    val hapusState: LiveData<Event<Resource<Boolean>>> = _hapusState

    private val _sedangProses = MutableLiveData(false)
    val sedangProses: LiveData<Boolean> = _sedangProses

    /**
     * Jadwal murajaah untuk data yang sedang diisi.
     * - Setoran baru / belum pernah dimurajaah: dihitung dari tanggal setoran.
     * - Sudah pernah dimurajaah: jadwal lama dipertahankan,
     *   karena jadwalnya sudah ditentukan oleh riwayat murajaah (Minggu 3).
     */
    fun hitungJadwal(status: StatusKelancaran, tanggalSetoran: Date): Date {
        val asal = setoranAsal
        val jadwalLama = asal?.jadwalMurajaah?.toDate()
        return if (asal != null && asal.jumlahMurajaah > 0 && jadwalLama != null) jadwalLama
        else status.hitungJadwalMurajaah(tanggalSetoran)
    }

    fun muat(id: String) {
        if (_muatState.value != null) return // sudah dimuat sebelumnya
        _muatState.value = Resource.Loading
        viewModelScope.launch {
            val hasil = repository.ambilSetoran(id)
            if (hasil is Resource.Success) setoranAsal = hasil.data
            _muatState.value = hasil
        }
    }

    fun simpan(setoran: Setoran) {
        _sedangProses.value = true
        viewModelScope.launch {
            _simpanState.value = Event(repository.simpan(setoran))
            _sedangProses.value = false
        }
    }

    fun hapus(id: String) {
        _sedangProses.value = true
        viewModelScope.launch {
            _hapusState.value = Event(repository.hapus(id))
            _sedangProses.value = false
        }
    }
}
