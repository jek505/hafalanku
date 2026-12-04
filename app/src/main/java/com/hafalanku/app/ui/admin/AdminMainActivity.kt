package com.hafalanku.app.ui.admin

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.hafalanku.app.R
import com.hafalanku.app.data.model.User
import com.hafalanku.app.data.repository.AdminState
import com.hafalanku.app.databinding.ActivityAdminMainBinding
import com.hafalanku.app.ui.auth.LoginActivity
import com.hafalanku.app.viewmodel.AdminViewModel
import com.hafalanku.app.viewmodel.AuthViewModel

/**
 * Dashboard utama untuk peran Admin (Pembimbing/Ustadz).
 * Menampilkan daftar seluruh santri beserta pencarian cepat untuk mengecek hafalan mereka.
 */
class AdminMainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminMainBinding
    private val adminViewModel: AdminViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()
    private lateinit var adapter: SantriAdapter

    private var semuaSantri: List<User> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val admin = authViewModel.currentUser
        binding.tvSapaanAdmin.text = admin?.displayName?.takeIf { it.isNotBlank() }
            ?: getString(R.string.admin_default_nama)
        binding.tvJumlahSantri.text = getString(R.string.admin_jumlah_santri, 0)

        binding.btnLogoutAdmin.setOnClickListener { konfirmasiLogout() }

        adapter = SantriAdapter { santri ->
            val intent = Intent(this, AdminHafalanSantriActivity::class.java).apply {
                putExtra(AdminHafalanSantriActivity.EXTRA_USER_ID, santri.uid)
                putExtra(AdminHafalanSantriActivity.EXTRA_NAMA_SANTRI, santri.nama)
                putExtra(AdminHafalanSantriActivity.EXTRA_EMAIL_SANTRI, santri.email)
            }
            startActivity(intent)
        }

        binding.rvSantri.layoutManager = LinearLayoutManager(this)
        binding.rvSantri.adapter = adapter

        binding.etCariSantri.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                terapkanPencarian(s?.toString().orEmpty())
            }
        })

        adminViewModel.daftarSantri.observe(this) { hasil ->
            when (hasil) {
                is AdminState.Loading -> {
                    binding.progressAdmin.visibility = View.VISIBLE
                    binding.tvKosongAdmin.visibility = View.GONE
                }
                is AdminState.Success -> {
                    binding.progressAdmin.visibility = View.GONE
                    semuaSantri = hasil.data
                    binding.tvJumlahSantri.text = getString(R.string.admin_jumlah_santri, semuaSantri.size)
                    terapkanPencarian(binding.etCariSantri.text?.toString().orEmpty())
                }
                is AdminState.Error -> {
                    binding.progressAdmin.visibility = View.GONE
                    binding.tvKosongAdmin.visibility = View.VISIBLE
                    binding.tvKosongAdmin.text = hasil.pesan
                }
            }
        }
    }

    private fun terapkanPencarian(kataKunci: String) {
        val query = kataKunci.trim().lowercase()
        val tersaring = if (query.isEmpty()) {
            semuaSantri
        } else {
            semuaSantri.filter {
                it.nama.lowercase().contains(query) || it.email.lowercase().contains(query)
            }
        }
        adapter.submitList(tersaring)
        binding.tvKosongAdmin.visibility = if (tersaring.isEmpty()) View.VISIBLE else View.GONE
        binding.tvKosongAdmin.text = if (semuaSantri.isEmpty()) {
            getString(R.string.admin_santri_kosong)
        } else {
            getString(R.string.admin_santri_tidak_ditemukan)
        }
    }

    private fun konfirmasiLogout() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.logout_judul)
            .setMessage(R.string.logout_pesan)
            .setNegativeButton(R.string.batal, null)
            .setPositiveButton(R.string.logout) { _, _ ->
                authViewModel.logout()
                val intent = Intent(this, LoginActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
            }
            .show()
    }
}
