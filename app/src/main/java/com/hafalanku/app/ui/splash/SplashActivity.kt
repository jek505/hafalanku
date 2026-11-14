package com.hafalanku.app.ui.splash

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.hafalanku.app.databinding.ActivitySplashBinding
import com.hafalanku.app.ui.auth.LoginActivity
import com.hafalanku.app.ui.main.MainActivity
import com.hafalanku.app.viewmodel.AuthViewModel

/**
 * Layar pertama yang dibuka. Tugasnya hanya mengecek sesi:
 * - sudah login  -> langsung ke MainActivity
 * - belum login  -> ke LoginActivity
 */
@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(ActivitySplashBinding.inflate(layoutInflater).root)

        val tujuan = if (viewModel.isLoggedIn()) {
            MainActivity::class.java
        } else {
            LoginActivity::class.java
        }
        startActivity(Intent(this, tujuan))
        finish() // agar tombol back tidak kembali ke splash
    }
}
