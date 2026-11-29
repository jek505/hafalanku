package com.hafalanku.app.ui.setoran

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.hafalanku.app.R
import com.hafalanku.app.data.model.Setoran
import com.hafalanku.app.data.model.StatusKelancaran
import com.hafalanku.app.databinding.FragmentSetoranBinding
import com.hafalanku.app.ui.detail.DetailSetoranActivity
import com.hafalanku.app.ui.form.FormSetoranActivity
import com.hafalanku.app.utils.Resource
import com.hafalanku.app.viewmodel.SetoranUiState
import com.hafalanku.app.viewmodel.SetoranViewModel

/**
 * Halaman daftar setoran: RecyclerView, pencarian, filter status,
 * tombol tambah, dan hapus dengan konfirmasi.
 */
class SetoranFragment : Fragment() {

    private var _binding: FragmentSetoranBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SetoranViewModel by viewModels()

    private val adapter = SetoranAdapter(
        onKlik = { bukaDetail(it.id) },        // ketuk = buka detail (Minggu 3)
        onTahan = { konfirmasiHapus(it) }      // tekan lama = hapus
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSetoranBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvSetoran.layoutManager = LinearLayoutManager(requireContext())
        binding.rvSetoran.adapter = adapter

        aturPencarian()
        aturFilterStatus()

        binding.fabTambah.setOnClickListener { bukaForm(null) }
        binding.btnCobaLagi.setOnClickListener { viewModel.muatUlang() }

        viewModel.uiState.observe(viewLifecycleOwner) { tampilkan(it) }
        viewModel.hapusState.observe(viewLifecycleOwner) { event ->
            event.ambilJikaBelum()?.let { tanganiHasilHapus(it) }
        }
    }

    private fun aturPencarian() {
        binding.searchView.setQuery(viewModel.kataKunci, false)
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                binding.searchView.clearFocus() // tutup keyboard
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.cari(newText.orEmpty()) // hasil berubah setiap huruf diketik
                return true
            }
        })
    }

    private fun aturFilterStatus() {
        val chipAwal = when (viewModel.filterStatus) {
            StatusKelancaran.LANCAR -> R.id.chipLancar
            StatusKelancaran.KURANG_LANCAR -> R.id.chipKurang
            StatusKelancaran.ULANG -> R.id.chipUlang
            null -> R.id.chipSemua
        }
        binding.chipGroupStatus.check(chipAwal)

        binding.chipGroupStatus.setOnCheckedStateChangeListener { _, checkedIds ->
            val status = when (checkedIds.firstOrNull()) {
                R.id.chipLancar -> StatusKelancaran.LANCAR
                R.id.chipKurang -> StatusKelancaran.KURANG_LANCAR
                R.id.chipUlang -> StatusKelancaran.ULANG
                else -> null
            }
            viewModel.setFilterStatus(status)
        }
    }

    private fun tampilkan(state: SetoranUiState) {
        binding.progressBar.visibility = if (state is SetoranUiState.Loading) View.VISIBLE else View.GONE
        binding.rvSetoran.visibility = if (state is SetoranUiState.Data) View.VISIBLE else View.GONE

        when (state) {
            is SetoranUiState.Loading -> binding.layoutState.visibility = View.GONE
            is SetoranUiState.Data -> {
                binding.layoutState.visibility = View.GONE
                adapter.submitList(state.daftar)
            }
            is SetoranUiState.Kosong -> tampilkanState(
                R.drawable.ic_buku, R.string.setoran_kosong_judul, R.string.setoran_kosong_pesan
            )
            is SetoranUiState.TidakDitemukan -> tampilkanState(
                R.drawable.ic_cari, R.string.setoran_tidak_ditemukan_judul, R.string.setoran_tidak_ditemukan_pesan
            )
            is SetoranUiState.Error -> tampilkanState(
                R.drawable.ic_error, R.string.gagal_memuat_judul, state.pesan, tampilkanCobaLagi = true
            )
        }
    }

    /** Satu layout dipakai untuk empty, tidak ditemukan, dan error state */
    private fun tampilkanState(
        @DrawableRes ikon: Int,
        @StringRes judul: Int,
        @StringRes pesan: Int,
        tampilkanCobaLagi: Boolean = false
    ) {
        adapter.submitList(emptyList())
        binding.layoutState.visibility = View.VISIBLE
        binding.ivState.setImageResource(ikon)
        binding.tvStateJudul.setText(judul)
        binding.tvStatePesan.setText(pesan)
        binding.btnCobaLagi.visibility = if (tampilkanCobaLagi) View.VISIBLE else View.GONE
    }

    private fun bukaForm(idSetoran: String?) {
        val intent = Intent(requireContext(), FormSetoranActivity::class.java)
        if (idSetoran != null) intent.putExtra(FormSetoranActivity.EXTRA_ID_SETORAN, idSetoran)
        startActivity(intent)
    }

    private fun bukaDetail(idSetoran: String) {
        val intent = Intent(requireContext(), DetailSetoranActivity::class.java)
            .putExtra(DetailSetoranActivity.EXTRA_ID_SETORAN, idSetoran)
        startActivity(intent)
    }

    private fun konfirmasiHapus(setoran: Setoran) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.hapus_judul)
            .setMessage(getString(R.string.hapus_pesan, setoran.surah, setoran.rentangAyat))
            .setNegativeButton(R.string.batal, null)
            .setPositiveButton(R.string.hapus) { _, _ -> viewModel.hapus(setoran.id) }
            .show()
    }

    private fun tanganiHasilHapus(hasil: Resource<Boolean>) {
        when (hasil) {
            is Resource.Success -> {
                val pesan = if (hasil.data) R.string.hapus_berhasil else R.string.hapus_offline
                Toast.makeText(requireContext(), pesan, Toast.LENGTH_SHORT).show()
            }
            is Resource.Error -> Snackbar.make(binding.root, hasil.messageRes, Snackbar.LENGTH_LONG).show()
            is Resource.Loading -> Unit
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvSetoran.adapter = null
        _binding = null
    }
}
