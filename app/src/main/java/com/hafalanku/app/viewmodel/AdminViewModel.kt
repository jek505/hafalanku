package com.hafalanku.app.viewmodel

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.hafalanku.app.data.model.Setoran
import com.hafalanku.app.data.model.StatusKelancaran
import com.hafalanku.app.data.model.User
import com.hafalanku.app.data.repository.AdminRepository
import com.hafalanku.app.data.repository.AdminState
import kotlinx.coroutines.launch

class AdminViewModel : ViewModel() {

    private val repository = AdminRepository()

    val daftarSantri: LiveData<AdminState<List<User>>> =
        repository.pantauDaftarSantri().asLiveData()

    val jumlahSetoranMenungguPerUser: LiveData<Map<String, Int>> =
        repository.pantauJumlahSetoranMenunggu().asLiveData()

    private val _pesanAksi = MutableLiveData<String?>()
    val pesanAksi: LiveData<String?> = _pesanAksi

    fun bersihkanPesanAksi() {
        _pesanAksi.value = null
    }

    fun pantauSetoranSantri(userId: String): LiveData<AdminState<List<Setoran>>> =
        repository.pantauSetoranSantri(userId).asLiveData()

    fun setujuiAkunSantri(santri: User) {
        viewModelScope.launch {
            val hasil = repository.ubahStatusAkunSantri(santri.uid, User.STATUS_DISETUJUI)
            _pesanAksi.value = if (hasil.isSuccess) {
                "Akun ${santri.nama} berhasil disetujui."
            } else {
                "Gagal menyetujui akun: ${hasil.exceptionOrNull()?.localizedMessage}"
            }
        }
    }

    fun tolakAkunSantri(santri: User) {
        viewModelScope.launch {
            val hasil = repository.ubahStatusAkunSantri(santri.uid, User.STATUS_DITOLAK)
            _pesanAksi.value = if (hasil.isSuccess) {
                "Akun ${santri.nama} ditolak."
            } else {
                "Gagal menolak akun: ${hasil.exceptionOrNull()?.localizedMessage}"
            }
        }
    }

    fun tambahAkunSantri(context: Context, nama: String, email: String, password: String) {
        viewModelScope.launch {
            val hasil = repository.tambahAkunSantri(context.applicationContext, nama, email, password)
            _pesanAksi.value = if (hasil.isSuccess) {
                "Akun santri $nama berhasil dibuat dan langsung aktif."
            } else {
                "Gagal membuat akun santri: ${hasil.exceptionOrNull()?.localizedMessage}"
            }
        }
    }

    fun hapusAkunSpam(santri: User) {
        viewModelScope.launch {
            val hasil = repository.hapusAkunSpam(santri.uid)
            _pesanAksi.value = if (hasil.isSuccess) {
                "Akun santri ${santri.nama} beserta setorannya berhasil dihapus."
            } else {
                "Gagal menghapus akun: ${hasil.exceptionOrNull()?.localizedMessage}"
            }
        }
    }

    fun kirimResetPassword(santri: User) {
        viewModelScope.launch {
            val hasil = repository.kirimEmailResetPassword(santri.email)
            _pesanAksi.value = if (hasil.isSuccess) {
                "Tautan atur ulang kata sandi telah dikirim ke ${santri.email}."
            } else {
                "Gagal mengirim tautan atur ulang kata sandi: ${hasil.exceptionOrNull()?.localizedMessage}"
            }
        }
    }

    fun setujuiSetoran(setoran: Setoran, statusFinal: StatusKelancaran, catatanAdmin: String) {
        viewModelScope.launch {
            val hasil = repository.setujuiSetoran(setoran, statusFinal, catatanAdmin)
            _pesanAksi.value = if (hasil.isSuccess) {
                "Setoran ${setoran.surah} (${setoran.ayatAwal}-${setoran.ayatAkhir}) disetujui."
            } else {
                "Gagal menyetujui setoran: ${hasil.exceptionOrNull()?.localizedMessage}"
            }
        }
    }

    fun tolakSetoran(setoran: Setoran, alasan: String) {
        viewModelScope.launch {
            val hasil = repository.tolakSetoran(setoran.id, alasan)
            _pesanAksi.value = if (hasil.isSuccess) {
                "Setoran ${setoran.surah} ditolak."
            } else {
                "Gagal menolak setoran: ${hasil.exceptionOrNull()?.localizedMessage}"
            }
        }
    }

    fun hapusSetoran(setoran: Setoran) {
        viewModelScope.launch {
            val hasil = repository.hapusSetoranPalsu(setoran.id)
            _pesanAksi.value = if (hasil.isSuccess) {
                "Setoran palsu berhasil dihapus."
            } else {
                "Gagal menghapus setoran: ${hasil.exceptionOrNull()?.localizedMessage}"
            }
        }
    }
}
