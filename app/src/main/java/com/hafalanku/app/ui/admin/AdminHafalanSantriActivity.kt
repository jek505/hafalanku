package com.hafalanku.app.ui.admin

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.hafalanku.app.R
import com.hafalanku.app.data.model.Setoran
import com.hafalanku.app.data.model.StatusKelancaran
import com.hafalanku.app.data.repository.AdminState
import com.hafalanku.app.databinding.ActivityAdminHafalanSantriBinding
import com.hafalanku.app.viewmodel.AdminViewModel
import com.hafalanku.app.viewmodel.ProfilViewModel

/**
 * Layar pengecekan hafalan santri oleh Admin.
 * Menampilkan ringkasan statistik 4 metrik, filter status kelancaran, dan daftar setoran real-time.
 */
class AdminHafalanSantriActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminHafalanSantriBinding
    private val adminViewModel: AdminViewModel by viewModels()
    private val adapter = AdminSetoranAdapter()

    private var semuaSetoran: List<Setoran> = emptyList()
    private var filterAktif: StatusKelancaran? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminHafalanSantriBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val userId = intent.getStringExtra(EXTRA_USER_ID).orEmpty()
        val namaSantri = intent.getStringExtra(EXTRA_NAMA_SANTRI).orEmpty()
        val emailSantri = intent.getStringExtra(EXTRA_EMAIL_SANTRI).orEmpty()

        binding.toolbarDetailSantri.setNavigationOnClickListener { finish() }
        binding.tvNamaSantriHeader.text = namaSantri.ifBlank { getString(R.string.admin_santri_default_nama) }
        binding.tvEmailSantriHeader.text = emailSantri

        binding.rvSetoranSantri.layoutManager = LinearLayoutManager(this)
        binding.rvSetoranSantri.adapter = adapter

        binding.chipGroupAdminFilter.setOnCheckedStateChangeListener { _, checkedIds ->
            filterAktif = when (checkedIds.firstOrNull()) {
                R.id.chipAdminLancar -> StatusKelancaran.LANCAR
                R.id.chipAdminKurang -> StatusKelancaran.KURANG_LANCAR
                R.id.chipAdminUlang -> StatusKelancaran.ULANG
                else -> null
            }
            terapkanFilter()
        }

        adminViewModel.pantauSetoranSantri(userId).observe(this) { hasil ->
            when (hasil) {
                is AdminState.Loading -> {
                    binding.progressSantri.visibility = View.VISIBLE
                    binding.tvKosongSantri.visibility = View.GONE
                }
                is AdminState.Success -> {
                    binding.progressSantri.visibility = View.GONE
                    semuaSetoran = hasil.data
                    perbaruiStatistik(semuaSetoran)
                    terapkanFilter()
                }
                is AdminState.Error -> {
                    binding.progressSantri.visibility = View.GONE
                    binding.tvKosongSantri.visibility = View.VISIBLE
                    binding.tvKosongSantri.text = hasil.pesan
                }
            }
        }
    }

    private fun perbaruiStatistik(daftar: List<Setoran>) {
        val stat = ProfilViewModel.hitungStatistik(daftar)
        binding.tvAdminTotalSetoran.text = stat.totalSetoran.toString()
        binding.tvAdminTotalAyat.text = stat.totalAyat.toString()
        binding.tvAdminLancar.text = stat.jumlahLancar.toString()
        binding.tvAdminPerluMurajaah.text = stat.perluMurajaah.toString()
    }

    private fun terapkanFilter() {
        val hasil = if (filterAktif == null) {
            semuaSetoran
        } else {
            semuaSetoran.filter { it.statusKelancaran == filterAktif }
        }
        adapter.submitList(hasil)
        binding.tvKosongSantri.visibility = if (hasil.isEmpty()) View.VISIBLE else View.GONE
        binding.tvKosongSantri.text = if (semuaSetoran.isEmpty()) {
            getString(R.string.admin_hafalan_kosong)
        } else {
            getString(R.string.setoran_tidak_ditemukan_judul)
        }
    }

    companion object {
        const val EXTRA_USER_ID = "extra_user_id"
        const val EXTRA_NAMA_SANTRI = "extra_nama_santri"
        const val EXTRA_EMAIL_SANTRI = "extra_email_santri"
    }
}
