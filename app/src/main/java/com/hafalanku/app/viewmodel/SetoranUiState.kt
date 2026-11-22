package com.hafalanku.app.viewmodel

import androidx.annotation.StringRes
import com.hafalanku.app.data.model.Setoran

/**
 * Semua kemungkinan tampilan halaman daftar setoran (ketentuan 3.6).
 */
sealed class SetoranUiState {
    /** Loading state: data sedang dimuat */
    object Loading : SetoranUiState()

    /** Ada data yang cocok untuk ditampilkan */
    data class Data(val daftar: List<Setoran>) : SetoranUiState()

    /** Empty state: pengguna belum pernah mencatat setoran */
    object Kosong : SetoranUiState()

    /** Ada data, tapi tidak ada yang cocok dengan pencarian/filter */
    object TidakDitemukan : SetoranUiState()

    /** Error state: gagal memuat data */
    data class Error(@StringRes val pesan: Int) : SetoranUiState()
}
