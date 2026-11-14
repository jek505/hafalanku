package com.hafalanku.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseUser
import com.hafalanku.app.data.repository.AuthRepository
import com.hafalanku.app.utils.Resource
import kotlinx.coroutines.launch

/**
 * ViewModel menyimpan status login/register.
 * ViewModel tetap hidup saat layar diputar (rotasi),
 * jadi proses dan statusnya tidak hilang (ketentuan 3.4).
 */
class AuthViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _loginState = MutableLiveData<Resource<FirebaseUser>>()
    val loginState: LiveData<Resource<FirebaseUser>> = _loginState

    private val _registerState = MutableLiveData<Resource<FirebaseUser>>()
    val registerState: LiveData<Resource<FirebaseUser>> = _registerState

    val currentUser: FirebaseUser?
        get() = repository.currentUser

    fun isLoggedIn(): Boolean = repository.isLoggedIn()

    fun login(email: String, password: String) {
        _loginState.value = Resource.Loading
        viewModelScope.launch {
            _loginState.value = repository.login(email, password)
        }
    }

    fun register(nama: String, email: String, password: String) {
        _registerState.value = Resource.Loading
        viewModelScope.launch {
            _registerState.value = repository.register(nama, email, password)
        }
    }

    fun logout() {
        repository.logout()
    }
}
