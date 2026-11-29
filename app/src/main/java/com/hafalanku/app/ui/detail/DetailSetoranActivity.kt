package com.hafalanku.app.ui.detail

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.hafalanku.app.R
import com.hafalanku.app.data.model.DataSurah
import com.hafalanku.app.data.model.KategoriJadwal
import com.hafalanku.app.data.model.Setoran
import com.hafalanku.app.databinding.ActivityDetailSetoranBinding
import com.hafalanku.app.ui.common.DialogMurajaah
import com.hafalanku.app.ui.form.FormSetoranActivity
import com.hafalanku.app.utils.JadwalUtil
import com.hafalanku.app.utils.Resource
import com.hafalanku.app.utils.TanggalUtil
import com.hafalanku.app.viewmodel.DetailSetoranViewModel
import java.util.Date

/**
 * Halaman detail setoran (ketentuan 3.4).
 * Dibuka saat kartu di daftar diketuk.
 * Dari sini pengguna bisa edit, hapus, atau menandai sudah murajaah.
 */
class DetailSetoranActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailSetoranBinding
    private val viewModel: DetailSetoranViewModel by viewModels()

    private lateinit var idSetoran: String
    private var setoranSekarang: Setoran? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailSetoranBinding.inflate(layoutInflater)
        setContentView(binding.root)

        idSetoran = intent.getStringExtra(EXTRA_ID_SETORAN) ?: run {
            finish()
            return
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setTitle(R.string.judul_detail_setoran)
        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.btnSelesaiMurajaah.setOnClickListener {
            setoranSekarang?.let { setoran ->
                DialogMurajaah.tampilkan(this, setoran) { status ->
                    viewModel.selesaiMurajaah(setoran, status)
                }
            }
        }

        viewModel.atur(idSetoran)
        amatiViewModel()
    }

    private fun amatiViewModel() {
        viewModel.setoran.observe(this) { hasil ->
            when (hasil) {
                is Resource.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.konten.visibility = View.GONE
                }
                is Resource.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.konten.visibility = View.VISIBLE
                    tampilkan(hasil.data)
                }
                is Resource.Error -> {
                    // Data hilang karena dihapus dari halaman lain, atau gagal dimuat
                    if (!viewModel.sedangMenghapus) {
                        Toast.makeText(this, hasil.messageRes, Toast.LENGTH_LONG).show()
                        finish()
                    }
                }
            }
        }

        viewModel.sedangProses.observe(this) { proses ->
            binding.progressAksi.visibility = if (proses) View.VISIBLE else View.GONE
            binding.btnSelesaiMurajaah.isEnabled = !proses
        }

        viewModel.hapusState.observe(this) { event ->
            event.ambilJikaBelum()?.let { hasil ->
                when (hasil) {
                    is Resource.Success -> {
                        val pesan = if (hasil.data) R.string.hapus_berhasil else R.string.hapus_offline
                        Toast.makeText(this, pesan, Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    is Resource.Error -> Snackbar.make(binding.root, hasil.messageRes, Snackbar.LENGTH_LONG).show()
                    is Resource.Loading -> Unit
                }
            }
        }

        viewModel.murajaahState.observe(this) { event ->
            event.ambilJikaBelum()?.let { hasil ->
                val pesan = when (hasil) {
                    is Resource.Success -> if (hasil.data) R.string.murajaah_berhasil else R.string.murajaah_offline
                    is Resource.Error -> hasil.messageRes
                    is Resource.Loading -> return@let
                }
                Snackbar.make(binding.root, pesan, Snackbar.LENGTH_LONG).show()
            }
        }
    }

    private fun tampilkan(setoran: Setoran) {
        setoranSekarang = setoran
        val status = setoran.statusKelancaran

        // Bagian atas: nama surah, ayat, juz, status
        binding.tvSurah.text = setoran.surah
        binding.tvAyatJuz.text = getString(R.string.format_ayat_juz, setoran.rentangAyat, setoran.juz)
        binding.tvInfoSurah.text = DataSurah.dariNomor(setoran.nomorSurah)?.let {
            getString(R.string.format_info_surah, it.nomor, it.jumlahAyat)
        }.orEmpty()

        binding.tvStatus.setText(status.label)
        binding.tvStatus.setTextColor(ContextCompat.getColor(this, status.warna))
        binding.tvStatus.backgroundTintList =
            ColorStateList.valueOf(ContextCompat.getColor(this, status.warnaLatar))

        // Rincian jadwal
        val jadwal = setoran.jadwalMurajaah?.toDate()
        binding.tvJadwalMurajaah.text = TanggalUtil.formatPanjang(jadwal)
        if (jadwal != null) {
            val selisih = TanggalUtil.selisihHari(Date(), jadwal)
            binding.tvSisaHari.text = JadwalUtil.teksWaktu(this, selisih)
            binding.tvSisaHari.setTextColor(
                ContextCompat.getColor(this, KategoriJadwal.dariSelisih(selisih).warna)
            )
            binding.tvSisaHari.visibility = View.VISIBLE
        } else {
            binding.tvSisaHari.visibility = View.GONE
        }

        binding.tvTanggalSetoran.text = TanggalUtil.formatPanjang(setoran.tanggalSetoran?.toDate())
        binding.tvJumlahMurajaah.text = getString(R.string.format_jumlah_murajaah, setoran.jumlahMurajaah)
        binding.tvTerakhirMurajaah.text = setoran.terakhirMurajaah?.let {
            TanggalUtil.formatPanjang(it.toDate())
        } ?: getString(R.string.belum_pernah)

        binding.tvCatatan.text = setoran.catatan.ifBlank { getString(R.string.tidak_ada_catatan) }

        invalidateOptionsMenu()
    }

    // ---------------- Menu edit & hapus ----------------

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_detail_setoran, menu)
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        // Tombol baru aktif setelah data selesai dimuat
        val siap = setoranSekarang != null
        menu.findItem(R.id.action_edit)?.isEnabled = siap
        menu.findItem(R.id.action_hapus)?.isEnabled = siap
        return super.onPrepareOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean = when (item.itemId) {
        R.id.action_edit -> {
            val intent = Intent(this, FormSetoranActivity::class.java)
                .putExtra(FormSetoranActivity.EXTRA_ID_SETORAN, idSetoran)
            startActivity(intent)
            true
        }
        R.id.action_hapus -> {
            konfirmasiHapus()
            true
        }
        else -> super.onOptionsItemSelected(item)
    }

    private fun konfirmasiHapus() {
        val setoran = setoranSekarang ?: return
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.hapus_judul)
            .setMessage(getString(R.string.hapus_pesan, setoran.surah, setoran.rentangAyat))
            .setNegativeButton(R.string.batal, null)
            .setPositiveButton(R.string.hapus) { _, _ -> viewModel.hapus(idSetoran) }
            .show()
    }

    companion object {
        const val EXTRA_ID_SETORAN = "extra_id_setoran"
    }
}
