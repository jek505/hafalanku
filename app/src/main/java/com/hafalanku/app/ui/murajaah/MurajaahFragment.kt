package com.hafalanku.app.ui.murajaah

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.hafalanku.app.databinding.FragmentMurajaahBinding

/**
 * Jadwal murajaah.
 * Minggu 3: diisi daftar jadwal + notifikasi pengingat terjadwal.
 */
class MurajaahFragment : Fragment() {

    private var _binding: FragmentMurajaahBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMurajaahBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
