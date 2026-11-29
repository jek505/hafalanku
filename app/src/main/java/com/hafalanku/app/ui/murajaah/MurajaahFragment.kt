package com.hafalanku.app.ui.murajaah

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.hafalanku.app.R
import com.hafalanku.app.data.model.Setoran
import com.hafalanku.app.databinding.FragmentMurajaahBinding
import com.hafalanku.app.ui.common.DialogMurajaah
import com.hafalanku.app.ui.detail.DetailSetoranActivity
import com.hafalanku.app.utils.Resource
import com.hafalanku.app.viewmodel.MurajaahUiState
import com.hafalanku.app.viewmodel.MurajaahViewModel

/**
 * Halaman Jadwal Murajaah: hafalan dikelompokkan menurut waktunya,
 * dan bisa langsung ditandai "Selesai" dari sini.
 */
class MurajaahFragment : Fragment() {

    private var _binding: FragmentMurajaahBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MurajaahViewModel by viewModels()

    private val adapter = MurajaahAdapter(
        onKlik = { bukaDetail(it) },
        onSelesai = { tandaiSelesai(it) }
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMurajaahBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvMurajaah.layoutManager = LinearLayoutManager(requireContext())
        binding.rvMurajaah.adapter = adapter
        binding.btnCobaLagi.setOnClickListener { viewModel.muatUlang() }

        viewModel.uiState.observe(viewLifecycleOwner) { tampilkan(it) }
        viewModel.murajaahState.observe(viewLifecycleOwner) { event ->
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

    private fun tampilkan(state: MurajaahUiState) {
        binding.progressBar.visibility = if (state is MurajaahUiState.Loading) View.VISIBLE else View.GONE
        binding.rvMurajaah.visibility = if (state is MurajaahUiState.Data) View.VISIBLE else View.GONE

        when (state) {
            is MurajaahUiState.Loading -> binding.layoutState.visibility = View.GONE
            is MurajaahUiState.Data -> {
                binding.layoutState.visibility = View.GONE
                adapter.submitList(state.item)
            }
            is MurajaahUiState.Kosong -> tampilkanState(
                R.drawable.ic_jadwal, R.string.murajaah_kosong_judul, R.string.murajaah_kosong_pesan
            )
            is MurajaahUiState.Error -> tampilkanState(
                R.drawable.ic_error, R.string.gagal_memuat_judul, state.pesan, tampilkanCobaLagi = true
            )
        }
    }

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

    private fun bukaDetail(setoran: Setoran) {
        val intent = Intent(requireContext(), DetailSetoranActivity::class.java)
            .putExtra(DetailSetoranActivity.EXTRA_ID_SETORAN, setoran.id)
        startActivity(intent)
    }

    private fun tandaiSelesai(setoran: Setoran) {
        DialogMurajaah.tampilkan(requireContext(), setoran) { status ->
            viewModel.selesaiMurajaah(setoran, status)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvMurajaah.adapter = null
        _binding = null
    }
}
