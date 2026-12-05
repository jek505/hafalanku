package com.hafalanku.app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.hafalanku.app.data.repository.AdminRepository
import com.hafalanku.app.databinding.ActivityLoginBinding
import com.hafalanku.app.ui.admin.AdminMainActivity
import com.hafalanku.app.ui.main.MainActivity
import com.hafalanku.app.utils.Resource
import com.hafalanku.app.utils.Validator
import com.hafalanku.app.viewmodel.AuthViewModel
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener { attemptLogin() }
        binding.tvToRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        observeLogin()
    }

    private fun attemptLogin() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()

        // Validasi dulu sebelum menghubungi server
        val emailError = Validator.email(email)
        val passwordError = Validator.password(password)

        binding.tilEmail.error = emailError?.let { getString(it) }
        binding.tilPassword.error = passwordError?.let { getString(it) }

        if (emailError == null && passwordError == null) {
            viewModel.login(email, password)
        }
    }

    private fun observeLogin() {
        viewModel.loginState.observe(this) { state ->
            when (state) {
                is Resource.Loading -> setLoading(true)
                is Resource.Success -> {
                    setLoading(false)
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
        binding.btnLogin.isEnabled = !isLoading
        binding.tvToRegister.isEnabled = !isLoading
    }

    private fun goToMain() {
        lifecycleScope.launch {
            val uid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
            val profil = AdminRepository().ambilProfilPengguna(uid)
            when {
                profil == null -> {
                    FirebaseAuth.getInstance().signOut()
                    MaterialAlertDialogBuilder(this@LoginActivity)
                        .setTitle("Akun Tidak Ditemukan")
                        .setMessage("Akun Anda tidak terdaftar atau telah dihapus oleh Admin/Pembimbing.")
                        .setPositiveButton("Mengerti", null)
                        .show()
                }
                profil.isAdmin -> {
                    val intent = Intent(this@LoginActivity, AdminMainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                    finish()
                }
                profil.isDisetujui -> {
                    val intent = Intent(this@LoginActivity, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                    finish()
                }
                profil.isDitolak -> {
                    FirebaseAuth.getInstance().signOut()
                    MaterialAlertDialogBuilder(this@LoginActivity)
                        .setTitle("Akun Ditolak")
                        .setMessage("Akun Anda telah ditolak oleh Admin/Pembimbing.")
                        .setPositiveButton("Mengerti", null)
                        .show()
                }
                else -> {
                    FirebaseAuth.getInstance().signOut()
                    MaterialAlertDialogBuilder(this@LoginActivity)
                        .setTitle("Akun Menunggu Persetujuan")
                        .setMessage("Akun Anda sedang menunggu persetujuan dari Admin/Pembimbing. Silakan hubungi admin atau coba lagi nanti.")
                        .setPositiveButton("Mengerti", null)
                        .show()
                }
            }
        }
    }
}
