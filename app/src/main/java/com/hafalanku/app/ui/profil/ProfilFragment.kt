package com.hafalanku.app.ui.profil

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.hafalanku.app.R
import com.hafalanku.app.databinding.FragmentProfilBinding
import com.hafalanku.app.ui.auth.LoginActivity
import com.hafalanku.app.viewmodel.AuthViewModel

class ProfilFragment : Fragment() {

    private var _binding: FragmentProfilBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfilBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val user = viewModel.currentUser
        binding.tvNama.text = user?.displayName?.takeIf { it.isNotBlank() }
            ?: getString(R.string.profil_nama_kosong)
        binding.tvEmail.text = user?.email.orEmpty()

        binding.btnLogout.setOnClickListener { konfirmasiLogout() }
    }

    private fun konfirmasiLogout() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.logout_judul)
            .setMessage(R.string.logout_pesan)
            .setNegativeButton(R.string.batal, null)
            .setPositiveButton(R.string.logout) { _, _ -> logout() }
            .show()
    }

    private fun logout() {
        viewModel.logout()
        val intent = Intent(requireContext(), LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
