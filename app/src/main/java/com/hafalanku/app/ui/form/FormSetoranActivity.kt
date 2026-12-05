package com.hafalanku.app.ui.form

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointBackward
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.Timestamp
import com.hafalanku.app.R
import com.hafalanku.app.data.model.DataSurah
import com.hafalanku.app.data.model.Setoran
import com.hafalanku.app.data.model.StatusKelancaran
import com.hafalanku.app.data.model.Surah
import com.hafalanku.app.databinding.ActivityFormSetoranBinding
import com.hafalanku.app.utils.Resource
import com.hafalanku.app.utils.TanggalUtil
import com.hafalanku.app.viewmodel.FormSetoranViewModel

/**
 * Satu layar untuk dua fungsi (ketentuan 3.2):
 * - Tambah setoran (Create) jika dibuka tanpa ID
 * - Edit setoran (Update) dan hapus (Delete) jika dibuka dengan ID
 */
class FormSetoranActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFormSetoranBinding
    private val viewModel: FormSetoranViewModel by viewModels()

    private var idSetoran: String? = null
    private val modeEdit get() = idSetoran != null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormSetoranBinding.inflate(layoutInflater)
        setContentView(binding.root)

        idSetoran = intent.getStringExtra(EXTRA_ID_SETORAN)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setTitle(if (modeEdit) R.string.judul_edit_setoran else R.string.judul_tambah_setoran)
        binding.toolbar.setNavigationOnClickListener { finish() }

        aturDropdownSurah()
        aturDropdownJuz()
        aturTanggal()
        aturStatus()

        // Hapus pesan error saat pengguna mulai memperbaiki isian
        binding.etAyatAwal.doAfterTextChanged {
            binding.tilAyatAwal.error = null
            perbaruiInfoJuz()
        }
        binding.etAyatAkhir.doAfterTextChanged {
            binding.tilAyatAkhir.error = null
            perbaruiInfoJuz()
        }

        binding.btnSimpan.setOnClickListener { validasiDanSimpan() }

        amatiViewModel()

        if (modeEdit) viewModel.muat(idSetoran!!)
    }

    /** Dipanggil setelah Android memulihkan isian form saat rotasi */
    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        perbaruiInfoSurah()
        perbaruiPratinjauJadwal()
    }

    // ---------------- Pengaturan input ----------------

    private fun aturDropdownSurah() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, DataSurah.semua.map { it.label })
        binding.actvSurah.setAdapter(adapter)
        binding.actvSurah.setOnItemClickListener { _, _, _, _ -> perbaruiInfoSurah() }
        binding.actvSurah.doAfterTextChanged {
            binding.tilSurah.error = null
            perbaruiInfoSurah()
        }
    }

    private fun aturDropdownJuz() {
        val daftarJuz = (1..30).map { getString(R.string.format_juz, it) }
        binding.actvJuz.setAdapter(TanpaFilterAdapter(this, daftarJuz))
        binding.actvJuz.setOnItemClickListener { _, _, _, _ -> binding.tilJuz.error = null }
    }

    private fun aturTanggal() {
        tampilkanTanggal()
        binding.etTanggal.setOnClickListener { bukaDatePicker() }
        binding.tilTanggal.setEndIconOnClickListener { bukaDatePicker() }

        // Jika date picker sedang terbuka saat layar diputar, sambungkan lagi listener-nya
        @Suppress("UNCHECKED_CAST")
        (supportFragmentManager.findFragmentByTag(TAG_DATE_PICKER) as? MaterialDatePicker<Long>)
            ?.addOnPositiveButtonClickListener { pilihTanggal(it) }
    }

    private fun bukaDatePicker() {
        if (supportFragmentManager.findFragmentByTag(TAG_DATE_PICKER) != null) return

        // Tanggal setoran tidak boleh di masa depan
        val batasan = CalendarConstraints.Builder()
            .setValidator(DateValidatorPointBackward.now())
            .build()

        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(R.string.label_tanggal)
            .setSelection(viewModel.tanggalDipilihUtc)
            .setCalendarConstraints(batasan)
            .build()
        picker.addOnPositiveButtonClickListener { pilihTanggal(it) }
        picker.show(supportFragmentManager, TAG_DATE_PICKER)
    }

    private fun pilihTanggal(utcMillis: Long) {
        viewModel.tanggalDipilihUtc = utcMillis
        tampilkanTanggal()
        perbaruiPratinjauJadwal()
    }

    private fun tampilkanTanggal() {
        binding.etTanggal.setText(TanggalUtil.format(TanggalUtil.utcKeLokal(viewModel.tanggalDipilihUtc)))
    }

    private fun aturStatus() {
        binding.chipGroupStatusForm.setOnCheckedStateChangeListener { _, _ ->
            binding.tvErrorStatus.visibility = View.GONE
            perbaruiPratinjauJadwal()
        }
    }

    private fun statusTerpilih(): StatusKelancaran? = when (binding.chipGroupStatusForm.checkedChipId) {
        R.id.chipFormLancar -> StatusKelancaran.LANCAR
        R.id.chipFormKurang -> StatusKelancaran.KURANG_LANCAR
        R.id.chipFormUlang -> StatusKelancaran.ULANG
        else -> null
    }

    private fun idChipStatus(status: StatusKelancaran): Int = when (status) {
        StatusKelancaran.LANCAR -> R.id.chipFormLancar
        StatusKelancaran.KURANG_LANCAR -> R.id.chipFormKurang
        StatusKelancaran.ULANG -> R.id.chipFormUlang
    }

    /** Menampilkan jumlah ayat surah terpilih dan menyesuaikan info juz */
    private fun perbaruiInfoSurah() {
        val surah = DataSurah.dariTeks(binding.actvSurah.text.toString())
        binding.tilSurah.helperText = surah?.let { getString(R.string.info_jumlah_ayat, it.jumlahAyat) }
        perbaruiInfoJuz()
    }

    /** Menampilkan petunjuk Juz yang sesuai dengan surah & ayat terpilih */
    private fun perbaruiInfoJuz() {
        val surah = DataSurah.dariTeks(binding.actvSurah.text.toString())
        if (surah == null) {
            binding.tilJuz.helperText = null
            return
        }
        val ayatAwal = binding.etAyatAwal.text.toString().toIntOrNull()
        val ayatAkhir = binding.etAyatAkhir.text.toString().toIntOrNull()
        val juzValid = DataSurah.daftarJuzUntukSurah(surah.nomor, ayatAwal, ayatAkhir)
        binding.tilJuz.helperText = if (juzValid.size == 1) {
            "Juz yang sesuai: Juz ${juzValid.first()}"
        } else {
            "Juz yang sesuai: Juz ${juzValid.first()}–${juzValid.last()}"
        }
        binding.tilJuz.error = null
    }

    /** Pratinjau kapan murajaah berikutnya, berubah mengikuti tanggal dan status */
    private fun perbaruiPratinjauJadwal() {
        val status = statusTerpilih()
        if (status == null) {
            binding.tvPratinjauJadwal.visibility = View.GONE
            return
        }
        val jadwal = viewModel.hitungJadwal(status, TanggalUtil.utcKeLokal(viewModel.tanggalDipilihUtc))
        binding.tvPratinjauJadwal.text = getString(R.string.format_murajaah, TanggalUtil.format(jadwal))
        binding.tvPratinjauJadwal.visibility = View.VISIBLE
    }

    // ---------------- Mode edit ----------------

    private fun isiForm(setoran: Setoran) {
        if (viewModel.formSudahDiisi) return // jangan timpa isian saat layar diputar

        DataSurah.dariNomor(setoran.nomorSurah)?.let { binding.actvSurah.setText(it.label, false) }
        binding.etAyatAwal.setText(setoran.ayatAwal.toString())
        binding.etAyatAkhir.setText(setoran.ayatAkhir.toString())
        binding.actvJuz.setText(getString(R.string.format_juz, setoran.juz), false)
        binding.etCatatan.setText(setoran.catatan)
        binding.chipGroupStatusForm.check(idChipStatus(setoran.statusKelancaran))

        setoran.tanggalSetoran?.toDate()?.let { viewModel.tanggalDipilihUtc = TanggalUtil.lokalKeUtc(it) }
        tampilkanTanggal()
        perbaruiInfoSurah()
        perbaruiPratinjauJadwal()

        viewModel.formSudahDiisi = true
    }

    // ---------------- Validasi dan simpan ----------------

    private fun validasiDanSimpan() {
        var valid = true

        // 1. Surah
        val surah: Surah? = DataSurah.dariTeks(binding.actvSurah.text.toString())
        binding.tilSurah.error = when {
            binding.actvSurah.text.isNullOrBlank() -> getString(R.string.error_surah_kosong)
            surah == null -> getString(R.string.error_surah_tidak_valid)
            else -> null
        }
        if (surah == null) valid = false

        // 2. Ayat awal dan akhir
        val maksAyat = surah?.jumlahAyat ?: Int.MAX_VALUE
        val ayatAwal = binding.etAyatAwal.text.toString().toIntOrNull()
        val ayatAkhir = binding.etAyatAkhir.text.toString().toIntOrNull()

        binding.tilAyatAwal.error = pesanErrorAyat(ayatAwal, maksAyat)
        binding.tilAyatAkhir.error = pesanErrorAyat(ayatAkhir, maksAyat)
            ?: if (ayatAwal != null && ayatAkhir != null && ayatAkhir < ayatAwal) {
                getString(R.string.error_ayat_akhir_kecil)
            } else null
        if (binding.tilAyatAwal.error != null || binding.tilAyatAkhir.error != null) valid = false

        // 3. Juz (wajib dipilih dan harus sesuai dengan surah & ayat)
        val juz = binding.actvJuz.text.toString().filter { it.isDigit() }.toIntOrNull()
        val juzValid = if (surah != null) {
            DataSurah.daftarJuzUntukSurah(surah.nomor, ayatAwal, ayatAkhir)
        } else {
            (1..30).toList()
        }
        binding.tilJuz.error = when {
            juz == null || juz !in 1..30 -> getString(R.string.error_juz_kosong)
            surah != null && juz !in juzValid -> {
                if (juzValid.size == 1) {
                    "Surah ${surah.nama} berada di Juz ${juzValid.first()}"
                } else {
                    "Surah ${surah.nama} berada di Juz ${juzValid.first()}–${juzValid.last()}"
                }
            }
            else -> null
        }
        if (binding.tilJuz.error != null) valid = false

        // 4. Status
        val status = statusTerpilih()
        binding.tvErrorStatus.visibility = if (status == null) View.VISIBLE else View.GONE
        if (status == null) valid = false

        if (!valid || surah == null || ayatAwal == null || ayatAkhir == null || juz == null || status == null) return

        // Semua valid: susun data dan simpan
        val tanggal = TanggalUtil.utcKeLokal(viewModel.tanggalDipilihUtc)
        val dasar = viewModel.setoranAsal ?: Setoran(
            statusVerifikasi = Setoran.VERIFIKASI_MENUNGGU,
            catatanAdmin = ""
        )
        val setoran = dasar.copy(
            nomorSurah = surah.nomor,
            surah = surah.nama,
            ayatAwal = ayatAwal,
            ayatAkhir = ayatAkhir,
            juz = juz,
            tanggalSetoran = Timestamp(tanggal),
            status = status.name,
            catatan = binding.etCatatan.text.toString().trim(),
            jadwalMurajaah = Timestamp(viewModel.hitungJadwal(status, tanggal))
        )
        viewModel.simpan(setoran)
    }

    private fun pesanErrorAyat(ayat: Int?, maks: Int): String? = when {
        ayat == null -> getString(R.string.error_ayat_kosong)
        ayat < 1 || ayat > maks ->
            if (maks == Int.MAX_VALUE) getString(R.string.error_ayat_minimal)
            else getString(R.string.error_ayat_rentang, maks)
        else -> null
    }

    // ---------------- Hapus ----------------

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        if (modeEdit) menuInflater.inflate(R.menu.menu_form_setoran, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_hapus) {
            konfirmasiHapus()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun konfirmasiHapus() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.hapus_judul)
            .setMessage(R.string.hapus_pesan_form)
            .setNegativeButton(R.string.batal, null)
            .setPositiveButton(R.string.hapus) { _, _ -> idSetoran?.let { viewModel.hapus(it) } }
            .show()
    }

    // ---------------- Amati hasil dari ViewModel ----------------

    private fun amatiViewModel() {
        viewModel.sedangProses.observe(this) { proses ->
            binding.progressBar.visibility = if (proses) View.VISIBLE else View.GONE
            binding.btnSimpan.isEnabled = !proses
        }

        viewModel.muatState.observe(this) { hasil ->
            when (hasil) {
                is Resource.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.btnSimpan.isEnabled = false
                }
                is Resource.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnSimpan.isEnabled = true
                    isiForm(hasil.data)
                }
                is Resource.Error -> {
                    Toast.makeText(this, hasil.messageRes, Toast.LENGTH_LONG).show()
                    finish()
                }
            }
        }

        viewModel.simpanState.observe(this) { event ->
            event.ambilJikaBelum()?.let { hasil ->
                when (hasil) {
                    is Resource.Success -> {
                        val pesan = if (hasil.data) R.string.simpan_berhasil else R.string.simpan_offline
                        Toast.makeText(this, pesan, Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    is Resource.Error -> Snackbar.make(binding.root, hasil.messageRes, Snackbar.LENGTH_LONG).show()
                    is Resource.Loading -> Unit
                }
            }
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
    }

    companion object {
        const val EXTRA_ID_SETORAN = "extra_id_setoran"
        private const val TAG_DATE_PICKER = "date_picker_setoran"
    }
}
