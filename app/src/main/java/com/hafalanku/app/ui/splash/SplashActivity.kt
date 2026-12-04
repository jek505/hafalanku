package com.hafalanku.app.ui.splash

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import com.hafalanku.app.data.model.User
import com.hafalanku.app.data.repository.AdminRepository
import com.hafalanku.app.databinding.ActivitySplashBinding
import com.hafalanku.app.ui.admin.AdminMainActivity
import com.hafalanku.app.ui.auth.LoginActivity
import com.hafalanku.app.ui.main.MainActivity
import com.hafalanku.app.viewmodel.AuthViewModel
import kotlinx.coroutines.launch

/**
 * Layar pertama yang dibuka. Tugasnya mengecek sesi & role:
 * - belum login -> ke LoginActivity
 * - login (role admin) -> ke AdminMainActivity
 * - login (role santri) -> ke MainActivity
 */
@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(ActivitySplashBinding.inflate(layoutInflater).root)

        if (viewModel.isLoggedIn()) {
            lifecycleScope.launch {
                val uid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
                val role = AdminRepository().ambilRolePengguna(uid)
                val tujuan = if (role == User.ROLE_ADMIN) {
                    Intent(this@SplashActivity, AdminMainActivity::class.java)
                } else {
                    Intent(this@SplashActivity, MainActivity::class.java)
                }
                tujuan.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(tujuan)
                finish()
            }
        } else {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}
