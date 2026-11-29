package com.hafalanku.app.ui.main

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.hafalanku.app.R
import com.hafalanku.app.databinding.ActivityMainBinding
import com.hafalanku.app.ui.murajaah.MurajaahFragment
import com.hafalanku.app.ui.profil.ProfilFragment
import com.hafalanku.app.ui.setoran.SetoranFragment

/**
 * Halaman utama dengan BottomNavigationView (ketentuan 3.4).
 * Tiga tab: Setoran, Murajaah, Profil.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        binding.bottomNav.setOnItemSelectedListener { item ->
            val fragment: Fragment = when (item.itemId) {
                R.id.nav_setoran -> SetoranFragment()
                R.id.nav_murajaah -> MurajaahFragment()
                R.id.nav_profil -> ProfilFragment()
                else -> return@setOnItemSelectedListener false
            }
            supportActionBar?.title = item.title
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit()
            true
        }

        // Hanya pilih tab awal saat pertama kali dibuka.
        // Saat layar diputar, fragment lama dipulihkan otomatis oleh Android.
        if (savedInstanceState == null) {
            // Dibuka dari notifikasi pengingat -> langsung ke tab Murajaah
            val dariNotifikasi = intent.getStringExtra(EXTRA_BUKA_TAB) == TAB_MURAJAAH
            binding.bottomNav.selectedItemId = if (dariNotifikasi) R.id.nav_murajaah else R.id.nav_setoran
        } else {
            supportActionBar?.title = binding.bottomNav.menu
                .findItem(binding.bottomNav.selectedItemId)?.title
        }
    }

    companion object {
        const val EXTRA_BUKA_TAB = "extra_buka_tab"
        const val TAB_MURAJAAH = "murajaah"
    }
}
