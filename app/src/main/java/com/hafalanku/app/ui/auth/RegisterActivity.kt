package com.hafalanku.app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.hafalanku.app.R
import com.hafalanku.app.data.model.User
import com.hafalanku.app.data.repository.AdminRepository
import com.hafalanku.app.databinding.ActivityRegisterBinding
import com.hafalanku.app.ui.admin.AdminMainActivity
import com.hafalanku.app.ui.main.MainActivity
import com.hafalanku.app.utils.Resource
import com.hafalanku.app.utils.Validator
import com.hafalanku.app.viewmodel.AuthViewModel
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnRegister.setOnClickListener { attemptRegister() }
        binding.tvToLogin.setOnClickListener { finish() } // kembali ke login

        observeRegister()
    }

    private fun attemptRegister() {
        val nama = binding.etNama.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()
        val konfirmasi = binding.etKonfirmasi.text.toString()

        val namaError = Validator.nama(nama)
        val emailError = Validator.email(email)
        val passwordError = Validator.password(password)
        val konfirmasiError = Validator.konfirmasiPassword(password, konfirmasi)

        binding.tilNama.error = namaError?.let { getString(it) }
        binding.tilEmail.error = emailError?.let { getString(it) }
        binding.tilPassword.error = passwordError?.let { getString(it) }
        binding.tilKonfirmasi.error = konfirmasiError?.let { getString(it) }

        val semuaValid = listOf(namaError, emailError, passwordError, konfirmasiError)
            .all { it == null }
        if (semuaValid) {
            viewModel.register(nama, email, password)
        }
    }

    private fun observeRegister() {
        viewModel.registerState.observe(this) { state ->
            when (state) {
                is Resource.Loading -> setLoading(true)
                is Resource.Success -> {
                    setLoading(false)
                    Toast.makeText(this, R.string.register_berhasil, Toast.LENGTH_SHORT).show()
                    goToMain()
                }
                is Resource.Error -> {
                    setLoading(false)
                    Snackbar.make(binding.root, state.messageRes, Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun setLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.btnRegister.isEnabled = !isLoading
        binding.tvToLogin.isEnabled = !isLoading
    }

    private fun goToMain() {
        lifecycleScope.launch {
            val uid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
            val role = AdminRepository().ambilRolePengguna(uid)
            val tujuan = if (role == User.ROLE_ADMIN) {
                Intent(this@RegisterActivity, AdminMainActivity::class.java)
            } else {
                Intent(this@RegisterActivity, MainActivity::class.java)
            }
            tujuan.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(tujuan)
            finish()
        }
    }
}
