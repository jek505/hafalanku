package com.hafalanku.app.ui.setoran

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.hafalanku.app.databinding.FragmentSetoranBinding

/**
 * Daftar setoran hafalan.
 * Minggu 1: baru menampilkan empty state.
 * Minggu 2: diisi RecyclerView + CRUD + pencarian/filter.
 */
class SetoranFragment : Fragment() {

    private var _binding: FragmentSetoranBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSetoranBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null // mencegah memory leak
    }
}
