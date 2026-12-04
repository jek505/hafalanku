package com.hafalanku.app.ui.profil

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CompoundButton
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.hafalanku.app.R
import com.hafalanku.app.data.model.User
import com.hafalanku.app.databinding.FragmentProfilBinding
import com.hafalanku.app.notifikasi.NotifikasiHelper
import com.hafalanku.app.notifikasi.PengaturanPengingat
import com.hafalanku.app.notifikasi.PengingatScheduler
import com.hafalanku.app.ui.auth.LoginActivity
import com.hafalanku.app.utils.TanggalUtil
import com.hafalanku.app.viewmodel.AuthViewModel
import com.hafalanku.app.viewmodel.ProfilViewModel

/**
 * Halaman profil santri dengan tampilan Material Design 3:
 * Header gradien islami, avatar inisial, kartu statistik hafalan real-time,
 * pengaturan pengingat murajaah harian, dan logout.
 */
class ProfilFragment : Fragment() {

    private var _binding: FragmentProfilBinding? = null
    private val binding get() = _binding!!
    private val authViewModel: AuthViewModel by viewModels()
    private val profilViewModel: ProfilViewModel by viewModels()

    private lateinit var pengaturan: PengaturanPengingat

    private val izinPengingatLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { diizinkan ->
            if (diizinkan) aktifkanPengingat() else izinDitolak(dariSwitch = true)
        }

    private val izinUjiLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { diizinkan ->
            if (diizinkan) kirimUji() else izinDitolak(dariSwitch = false)
        }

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
        pengaturan = PengaturanPengingat(requireContext())

        val user = authViewModel.currentUser
        val namaTampil = user?.displayName?.takeIf { it.isNotBlank() }
            ?: getString(R.string.profil_nama_kosong)
        binding.tvNama.text = namaTampil
        binding.tvEmail.text = user?.email.orEmpty()
        binding.tvInisialProfil.text = User(nama = namaTampil).inisial

        profilViewModel.statistik.observe(viewLifecycleOwner) { stat ->
            binding.tvTotalSetoran.text = stat.totalSetoran.toString()
            binding.tvTotalAyat.text = stat.totalAyat.toString()
            binding.tvTotalLancar.text = stat.jumlahLancar.toString()
            binding.tvPerluMurajaah.text = stat.perluMurajaah.toString()
        }

        aturSwitchTanpaPemicu(pengaturan.aktif)
        tampilkanJam()

        binding.layoutJam.setOnClickListener { bukaPemilihJam() }
        binding.btnTesNotifikasi.setOnClickListener { mintaIzinLalu(izinUjiLauncher) { kirimUji() } }
        binding.btnLogout.setOnClickListener { konfirmasiLogout() }

        (childFragmentManager.findFragmentByTag(TAG_PEMILIH_JAM) as? MaterialTimePicker)
            ?.let { sambungkanPemilihJam(it) }
    }

    override fun onResume() {
        super.onResume()
        perbaruiStatusIzin()
    }

    private val pendengarSwitch = CompoundButton.OnCheckedChangeListener { _, aktif ->
        if (aktif) mintaIzinLalu(izinPengingatLauncher) { aktifkanPengingat() } else matikanPengingat()
    }

    private fun aturSwitchTanpaPemicu(aktif: Boolean) {
        binding.switchPengingat.setOnCheckedChangeListener(null)
        binding.switchPengingat.isChecked = aktif
        binding.switchPengingat.setOnCheckedChangeListener(pendengarSwitch)
        binding.layoutJam.isEnabled = aktif
        binding.layoutJam.alpha = if (aktif) 1f else 0.5f
    }

    private fun mintaIzinLalu(
        launcher: ActivityResultLauncher<String>,
        aksi: () -> Unit
    ) {
        if (NotifikasiHelper.izinDiberikan(requireContext())) {
            aksi()
            return
        }
        if (shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)) {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.izin_judul)
                .setMessage(R.string.izin_alasan)
                .setNegativeButton(R.string.batal) { _, _ -> aturSwitchTanpaPemicu(pengaturan.aktif) }
                .setPositiveButton(R.string.izinkan) { _, _ ->
                    launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                .setOnCancelListener { aturSwitchTanpaPemicu(pengaturan.aktif) }
                .show()
        } else {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun aktifkanPengingat() {
        pengaturan.aktif = true
        PengingatScheduler.jadwalkan(requireContext(), pengaturan.jam, pengaturan.menit)
        aturSwitchTanpaPemicu(true)
        perbaruiStatusIzin()
        Snackbar.make(
            binding.root,
            getString(R.string.pengingat_aktif_pesan, TanggalUtil.formatJam(pengaturan.jam, pengaturan.menit)),
            Snackbar.LENGTH_SHORT
        ).show()
    }

    private fun matikanPengingat() {
        pengaturan.aktif = false
        PengingatScheduler.batalkan(requireContext())
        aturSwitchTanpaPemicu(false)
        perbaruiStatusIzin()
    }

    private fun izinDitolak(dariSwitch: Boolean) {
        if (dariSwitch) {
            aturSwitchTanpaPemicu(false)
            pengaturan.aktif = false
        }
        Snackbar.make(binding.root, R.string.izin_ditolak, Snackbar.LENGTH_LONG)
            .setAction(R.string.buka_pengaturan) { bukaPengaturanNotifikasi() }
            .show()
    }

    private fun bukaPengaturanNotifikasi() {
        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, requireContext().packageName)
        startActivity(intent)
    }

    private fun perbaruiStatusIzin() {
        val izinHilang = pengaturan.aktif && !NotifikasiHelper.izinDiberikan(requireContext())
        binding.tvStatusIzin.visibility = if (izinHilang) View.VISIBLE else View.GONE
    }

    private fun kirimUji() {
        PengingatScheduler.kirimUji(requireContext())
        Snackbar.make(binding.root, R.string.notif_uji_dikirim, Snackbar.LENGTH_SHORT).show()
    }

    private fun tampilkanJam() {
        binding.tvJamPengingat.text = TanggalUtil.formatJam(pengaturan.jam, pengaturan.menit)
    }

    private fun bukaPemilihJam() {
        if (childFragmentManager.findFragmentByTag(TAG_PEMILIH_JAM) != null) return
        val pemilih = MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_24H)
            .setHour(pengaturan.jam)
            .setMinute(pengaturan.menit)
            .setTitleText(R.string.label_jam_pengingat)
            .build()
        sambungkanPemilihJam(pemilih)
        pemilih.show(childFragmentManager, TAG_PEMILIH_JAM)
    }

    private fun sambungkanPemilihJam(pemilih: MaterialTimePicker) {
        pemilih.addOnPositiveButtonClickListener {
            pengaturan.jam = pemilih.hour
            pengaturan.menit = pemilih.minute
            tampilkanJam()
            if (pengaturan.aktif) aktifkanPengingat()
        }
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
        PengingatScheduler.batalkan(requireContext())
        pengaturan.aktif = false

        authViewModel.logout()
        val intent = Intent(requireContext(), LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val TAG_PEMILIH_JAM = "pemilih_jam_pengingat"
    }
}
