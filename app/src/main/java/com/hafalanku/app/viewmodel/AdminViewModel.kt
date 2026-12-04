package com.hafalanku.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import com.hafalanku.app.data.model.Setoran
import com.hafalanku.app.data.model.User
import com.hafalanku.app.data.repository.AdminRepository
import com.hafalanku.app.data.repository.AdminState

class AdminViewModel : ViewModel() {

    private val repository = AdminRepository()

    val daftarSantri: LiveData<AdminState<List<User>>> =
        repository.pantauDaftarSantri().asLiveData()

    fun pantauSetoranSantri(userId: String): LiveData<AdminState<List<Setoran>>> =
        repository.pantauSetoranSantri(userId).asLiveData()
}
