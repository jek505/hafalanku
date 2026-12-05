package com.hafalanku.app.ui.admin

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.hafalanku.app.R
import com.hafalanku.app.data.model.Setoran
import com.hafalanku.app.data.model.StatusKelancaran
import com.hafalanku.app.data.model.User
import com.hafalanku.app.data.repository.AdminState
import com.hafalanku.app.databinding.ActivityAdminHafalanSantriBinding
import com.hafalanku.app.viewmodel.AdminViewModel
import com.hafalanku.app.viewmodel.ProfilViewModel

class AdminHafalanSantriActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminHafalanSantriBinding
    private val adminViewModel: AdminViewModel by viewModels()
    private lateinit var adapter: AdminSetoranAdapter

    private var semuaSetoran: List<Setoran> = emptyList()
    private var filterVerifikasi: String = "SEMUA"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminHafalanSantriBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val userId = intent.getStringExtra(EXTRA_USER_ID).orEmpty()
        val namaSantri = intent.getStringExtra(EXTRA_NAMA_SANTRI).orEmpty()
        val emailSantri = intent.getStringExtra(EXTRA_EMAIL_SANTRI).orEmpty()

        binding.toolbarDetailSantri.title = namaSantri.ifBlank { "Hafalan Santri" }
        binding.toolbarDetailSantri.setNavigationOnClickListener { finish() }
        binding.tvEmailDetailSantri.text = emailSantri

        val dataSantri = User(uid = userId, nama = namaSantri, email = emailSantri)
        binding.btnResetPasswordDetail.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Atur Ulang Kata Sandi Santri")
                .setMessage("Kirim tautan pengaturan ulang kata sandi ke email:\n$emailSantri?")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Kirim Tautan") { _, _ ->
                    adminViewModel.kirimResetPassword(dataSantri)
                }
                .show()
        }
        binding.btnHapusAkunDetail.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Hapus Akun Santri?")
                .setMessage("Akun $namaSantri ($emailSantri) dan seluruh data setorannya akan dihapus permanen. Lanjutkan?")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Hapus") { _, _ ->
                    adminViewModel.hapusAkunSpam(dataSantri)
                }
                .show()
        }

        adapter = AdminSetoranAdapter(
            onSetujui = { setoran -> tampilkanDialogSetujuiSetoran(setoran) },
            onTolak = { setoran -> tampilkanDialogTolakSetoran(setoran) },
            onHapus = { setoran -> konfirmasiHapusSetoran(setoran) }
        )

        binding.rvSetoranSantri.layoutManager = LinearLayoutManager(this)
        binding.rvSetoranSantri.adapter = adapter

        binding.chipGroupFilterSetoranAdmin.setOnCheckedStateChangeListener { _, checkedIds ->
            filterVerifikasi = when (checkedIds.firstOrNull()) {
                R.id.chipSetoranMenunggu -> "MENUNGGU"
                R.id.chipSetoranDisetujui -> "DISETUJUI"
                R.id.chipSetoranDitolak -> "DITOLAK"
                else -> "SEMUA"
            }
            terapkanFilter()
        }

        adminViewModel.pantauSetoranSantri(userId).observe(this) { state ->
            when (state) {
                is AdminState.Loading -> {
                    binding.progressSantri.visibility = View.VISIBLE
                    binding.tvKosongSantri.visibility = View.GONE
                }
                is AdminState.Success -> {
                    binding.progressSantri.visibility = View.GONE
                    semuaSetoran = state.data
                    val stat = ProfilViewModel.hitungStatistik(semuaSetoran.filter { it.isTerverifikasi })
                    val jumlahMenunggu = semuaSetoran.count { it.isMenungguVerifikasi }
                    binding.tvStatSetoranAdmin.text = stat.totalSetoran.toString()
                    binding.tvStatAyatAdmin.text = stat.totalAyat.toString()
                    binding.tvStatLancarAdmin.text = stat.jumlahLancar.toString()
                    binding.tvStatMenungguAdmin.text = jumlahMenunggu.toString()
                    terapkanFilter()
                }
                is AdminState.Error -> {
                    binding.progressSantri.visibility = View.GONE
                    binding.tvKosongSantri.visibility = View.VISIBLE
                    binding.tvKosongSantri.text = state.message
                }
            }
        }

        adminViewModel.pesanAksi.observe(this) { pesan ->
            if (!pesan.isNullOrBlank()) {
                Toast.makeText(this, pesan, Toast.LENGTH_LONG).show()
                adminViewModel.bersihkanPesanAksi()
                if (pesan.contains("berhasil dihapus", ignoreCase = true) &&
                    pesan.contains("Akun santri", ignoreCase = true)
                ) {
                    finish()
                }
            }
        }
    }

    private fun terapkanFilter() {
        val hasil = semuaSetoran.filter { item ->
            when (filterVerifikasi) {
                "MENUNGGU" -> item.isMenungguVerifikasi
                "DISETUJUI" -> item.isTerverifikasi
                "DITOLAK" -> item.isDitolakAdmin
                else -> true
            }
        }
        adapter.submitList(hasil)
        binding.tvKosongSantri.visibility = if (hasil.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun tampilkanDialogSetujuiSetoran(setoran: Setoran) {
        val pilihanStatus = arrayOf("Lancar (+7 hari)", "Kurang lancar (+3 hari)", "Perlu diulang (+1 hari)")
        val nilaiStatus = arrayOf(
            StatusKelancaran.LANCAR,
            StatusKelancaran.KURANG_LANCAR,
            StatusKelancaran.ULANG
        )
        var indexTerpilih = nilaiStatus.indexOfFirst { it.name == setoran.status }.coerceAtLeast(0)

        MaterialAlertDialogBuilder(this)
            .setTitle("Setujui Setoran ${setoran.surah} (${setoran.ayatAwal}-${setoran.ayatAkhir})")
            .setSingleChoiceItems(pilihanStatus, indexTerpilih) { _, which ->
                indexTerpilih = which
            }
            .setNegativeButton("Batal", null)
            .setPositiveButton("Setujui & Simpan") { _, _ ->
                adminViewModel.setujuiSetoran(
                    setoran = setoran,
                    statusFinal = nilaiStatus[indexTerpilih],
                    catatanAdmin = "Disetujui pembimbing"
                )
            }
            .show()
    }

    private fun tampilkanDialogTolakSetoran(setoran: Setoran) {
        val inputAlasan = EditText(this).apply {
            hint = "Alasan penolakan (misal: belum menyetor langsung)"
            setPadding(48, 24, 48, 24)
        }
        MaterialAlertDialogBuilder(this)
            .setTitle("Tolak Setoran ${setoran.surah}?")
            .setView(inputAlasan)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Tolak") { _, _ ->
                adminViewModel.tolakSetoran(setoran, inputAlasan.text.toString())
            }
            .show()
    }

    private fun konfirmasiHapusSetoran(setoran: Setoran) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus Setoran Palsu?")
            .setMessage("Hapus permanen setoran ${setoran.surah} (${setoran.ayatAwal}-${setoran.ayatAkhir})?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                adminViewModel.hapusSetoran(setoran)
            }
            .show()
    }

    companion object {
        const val EXTRA_USER_ID = "extra_user_id"
        const val EXTRA_NAMA_SANTRI = "extra_nama_santri"
        const val EXTRA_EMAIL_SANTRI = "extra_email_santri"
    }
}
