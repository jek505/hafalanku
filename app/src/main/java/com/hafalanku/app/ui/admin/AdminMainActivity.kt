package com.hafalanku.app.ui.admin

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import com.hafalanku.app.R
import com.hafalanku.app.data.model.User
import com.hafalanku.app.data.repository.AdminState
import com.hafalanku.app.databinding.ActivityAdminMainBinding
import com.hafalanku.app.ui.auth.LoginActivity
import com.hafalanku.app.viewmodel.AdminViewModel

class AdminMainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminMainBinding
    private val adminViewModel: AdminViewModel by viewModels()
    private lateinit var adapter: SantriAdapter

    private var semuaSantri: List<User> = emptyList()
    private var kataKunci: String = ""
    private var filterAkun: String = "SEMUA"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogoutAdmin.setOnClickListener { konfirmasiLogout() }

        adapter = SantriAdapter(
            onKlikSantri = { santri ->
                val intent = Intent(this, AdminHafalanSantriActivity::class.java).apply {
                    putExtra(AdminHafalanSantriActivity.EXTRA_USER_ID, santri.uid)
                    putExtra(AdminHafalanSantriActivity.EXTRA_NAMA_SANTRI, santri.nama)
                    putExtra(AdminHafalanSantriActivity.EXTRA_EMAIL_SANTRI, santri.email)
                }
                startActivity(intent)
            },
            onSetujuiAkun = { santri ->
                MaterialAlertDialogBuilder(this)
                    .setTitle("Setujui Akun Santri?")
                    .setMessage("Izinkan ${santri.nama} (${santri.email}) masuk ke aplikasi HafalanKu?")
                    .setNegativeButton("Batal", null)
                    .setPositiveButton("Setujui") { _, _ -> adminViewModel.setujuiAkunSantri(santri) }
                    .show()
            },
            onTolakAkun = { santri ->
                if (santri.isDitolak) {
                    MaterialAlertDialogBuilder(this)
                        .setTitle("Hapus Data Akun Spam?")
                        .setMessage("Hapus data profil ${santri.nama} dari daftar santri?")
                        .setNegativeButton("Batal", null)
                        .setPositiveButton("Hapus") { _, _ -> adminViewModel.hapusAkunSpam(santri) }
                        .show()
                } else {
                    MaterialAlertDialogBuilder(this)
                        .setTitle("Tolak Akun Santri?")
                        .setMessage("Akun ${santri.nama} tidak akan bisa masuk ke aplikasi.")
                        .setNegativeButton("Batal", null)
                        .setPositiveButton("Tolak") { _, _ -> adminViewModel.tolakAkunSantri(santri) }
                        .show()
                }
            },
            onResetPassword = { santri ->
                MaterialAlertDialogBuilder(this)
                    .setTitle("Atur Ulang Kata Sandi Santri")
                    .setMessage("Kirim tautan pengaturan ulang kata sandi ke email:\n${santri.email}?")
                    .setNegativeButton("Batal", null)
                    .setPositiveButton("Kirim Tautan") { _, _ ->
                        adminViewModel.kirimResetPassword(santri)
                    }
                    .show()
            }
        )

        binding.rvSantri.layoutManager = LinearLayoutManager(this)
        binding.rvSantri.adapter = adapter

        binding.etCariSantri.doAfterTextChanged { text ->
            kataKunci = text?.toString().orEmpty().trim()
            terapkanFilter()
        }

        binding.chipGroupFilterAkun.setOnCheckedStateChangeListener { _, checkedIds ->
            filterAkun = when (checkedIds.firstOrNull()) {
                R.id.chipMenungguAkun -> "MENUNGGU"
                R.id.chipSantriAktif -> "AKTIF"
                R.id.chipSantriDitolak -> "DITOLAK"
                else -> "SEMUA"
            }
            terapkanFilter()
        }

        adminViewModel.daftarSantri.observe(this) { state ->
            when (state) {
                is AdminState.Loading -> {
                    binding.progressAdmin.visibility = View.VISIBLE
                    binding.tvKosongAdmin.visibility = View.GONE
                }
                is AdminState.Success -> {
                    binding.progressAdmin.visibility = View.GONE
                    semuaSantri = state.data
                    val jumlahMenunggu = semuaSantri.count { it.isMenunggu }
                    binding.tvRingkasanAdmin.text =
                        "${semuaSantri.size} santri terdaftar · $jumlahMenunggu menunggu persetujuan"
                    terapkanFilter()
                }
                is AdminState.Error -> {
                    binding.progressAdmin.visibility = View.GONE
                    binding.tvKosongAdmin.visibility = View.VISIBLE
                    binding.tvKosongAdmin.text = state.message
                }
            }
        }

        adminViewModel.jumlahSetoranMenungguPerUser.observe(this) { mapMenunggu ->
            adapter.perbaruiJumlahSetoranMenunggu(mapMenunggu)
        }

        adminViewModel.pesanAksi.observe(this) { pesan ->
            if (!pesan.isNullOrBlank()) {
                Toast.makeText(this, pesan, Toast.LENGTH_LONG).show()
                adminViewModel.bersihkanPesanAksi()
            }
        }
    }

    private fun terapkanFilter() {
        val hasil = semuaSantri.filter { santri ->
            val cocokStatus = when (filterAkun) {
                "MENUNGGU" -> santri.isMenunggu
                "AKTIF" -> santri.isDisetujui
                "DITOLAK" -> santri.isDitolak
                else -> true
            }
            val cocokCari = kataKunci.isBlank() ||
                santri.nama.contains(kataKunci, ignoreCase = true) ||
                santri.email.contains(kataKunci, ignoreCase = true)
            cocokStatus && cocokCari
        }
        adapter.submitList(hasil)
        binding.tvKosongAdmin.visibility = if (hasil.isEmpty()) View.VISIBLE else View.GONE
        binding.tvKosongAdmin.text = if (semuaSantri.isEmpty()) {
            "Belum ada santri yang terdaftar."
        } else {
            "Tidak ada santri yang cocok dengan penyaring."
        }
    }

    private fun konfirmasiLogout() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Keluar dari akun Admin?")
            .setMessage("Kamu perlu masuk lagi untuk mengelola santri dan menyetujui setoran.")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Keluar") { _, _ ->
                FirebaseAuth.getInstance().signOut()
                val intent = Intent(this, LoginActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
                finish()
            }
            .show()
    }
}
