package com.hafalanku.app.viewmodel

import androidx.annotation.StringRes
import com.hafalanku.app.data.model.KategoriJadwal
import com.hafalanku.app.data.model.Setoran

/** Satu baris di daftar jadwal: bisa judul kelompok, bisa kartu hafalan */
sealed class MurajaahItem {
    abstract val kunci: String

    data class Judul(val kategori: KategoriJadwal, val jumlah: Int) : MurajaahItem() {
        override val kunci = "judul_${kategori.name}"
    }

    data class Hafalan(val setoran: Setoran, val selisihHari: Int) : MurajaahItem() {
        override val kunci = setoran.id
        val kategori: KategoriJadwal get() = KategoriJadwal.dariSelisih(selisihHari)
    }
}

/** Semua kemungkinan tampilan halaman Jadwal Murajaah */
sealed class MurajaahUiState {
    object Loading : MurajaahUiState()
    object Kosong : MurajaahUiState()
    data class Data(val item: List<MurajaahItem>) : MurajaahUiState()
    data class Error(@StringRes val pesan: Int) : MurajaahUiState()
}
