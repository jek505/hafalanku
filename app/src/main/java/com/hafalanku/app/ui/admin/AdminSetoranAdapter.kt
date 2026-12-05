package com.hafalanku.app.ui.admin

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.hafalanku.app.data.model.Setoran
import com.hafalanku.app.databinding.ItemAdminSetoranBinding
import java.text.SimpleDateFormat
import java.util.Locale

class AdminSetoranAdapter(
    private val onSetujui: (Setoran) -> Unit,
    private val onTolak: (Setoran) -> Unit,
    private val onHapus: (Setoran) -> Unit
) : ListAdapter<Setoran, AdminSetoranAdapter.ViewHolder>(DIFF) {

    private val formatTanggal = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))

    inner class ViewHolder(private val binding: ItemAdminSetoranBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: Setoran) {
            binding.tvSurahAdmin.text = "${item.surah} (${item.ayatAwal}–${item.ayatAkhir})"
            binding.tvDetailAyatAdmin.text = "Juz ${item.juz} · ${(item.ayatAkhir - item.ayatAwal + 1).coerceAtLeast(1)} ayat"

            val tglSetor = item.tanggalSetoran?.toDate()?.let { formatTanggal.format(it) } ?: "-"
            val tglMurajaah = item.jadwalMurajaah?.toDate()?.let { formatTanggal.format(it) } ?: "-"
            binding.tvTanggalAdmin.text = "Setor: $tglSetor · Murajaah: $tglMurajaah"

            when (item.status.uppercase()) {
                "LANCAR" -> {
                    binding.tvBadgeStatusAdmin.text = "Lancar"
                    binding.tvBadgeStatusAdmin.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#D1E7DD"))
                    binding.tvBadgeStatusAdmin.setTextColor(Color.parseColor("#0F5132"))
                }
                "KURANG_LANCAR" -> {
                    binding.tvBadgeStatusAdmin.text = "Kurang lancar"
                    binding.tvBadgeStatusAdmin.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FFF3CD"))
                    binding.tvBadgeStatusAdmin.setTextColor(Color.parseColor("#856404"))
                }
                else -> {
                    binding.tvBadgeStatusAdmin.text = "Perlu diulang"
                    binding.tvBadgeStatusAdmin.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#F8D7DA"))
                    binding.tvBadgeStatusAdmin.setTextColor(Color.parseColor("#842029"))
                }
            }

            if (item.catatan.isNotBlank()) {
                binding.tvCatatanSantriAdmin.visibility = View.VISIBLE
                binding.tvCatatanSantriAdmin.text = "Catatan santri: ${item.catatan}"
            } else {
                binding.tvCatatanSantriAdmin.visibility = View.GONE
            }

            when {
                item.isMenungguVerifikasi -> {
                    binding.tvBadgeVerifikasi.text = "⏳ Menunggu Persetujuan"
                    binding.tvBadgeVerifikasi.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FFF3CD"))
                    binding.tvBadgeVerifikasi.setTextColor(Color.parseColor("#856404"))
                    binding.layoutAksiVerifikasiSetoran.visibility = View.VISIBLE
                    binding.btnTolakSetoran.visibility = View.VISIBLE
                    binding.btnSetujuiSetoran.visibility = View.VISIBLE
                }
                item.isDitolakAdmin -> {
                    binding.tvBadgeVerifikasi.text = "❌ Ditolak Admin"
                    binding.tvBadgeVerifikasi.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#F8D7DA"))
                    binding.tvBadgeVerifikasi.setTextColor(Color.parseColor("#842029"))
                    binding.layoutAksiVerifikasiSetoran.visibility = View.VISIBLE
                    binding.btnTolakSetoran.visibility = View.GONE
                    binding.btnSetujuiSetoran.visibility = View.VISIBLE
                }
                else -> {
                    binding.tvBadgeVerifikasi.text = "✅ Disetujui"
                    binding.tvBadgeVerifikasi.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#D1E7DD"))
                    binding.tvBadgeVerifikasi.setTextColor(Color.parseColor("#0F5132"))
                    binding.layoutAksiVerifikasiSetoran.visibility = View.GONE
                }
            }

            if (item.catatanAdmin.isNotBlank()) {
                binding.tvCatatanAdmin.visibility = View.VISIBLE
                binding.tvCatatanAdmin.text = "Catatan Admin: ${item.catatanAdmin}"
            } else {
                binding.tvCatatanAdmin.visibility = View.GONE
            }

            binding.btnSetujuiSetoran.setOnClickListener { onSetujui(item) }
            binding.btnTolakSetoran.setOnClickListener { onTolak(item) }
            binding.btnHapusSetoranPalsu.setOnClickListener { onHapus(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAdminSetoranBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Setoran>() {
            override fun areItemsTheSame(oldItem: Setoran, newItem: Setoran) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Setoran, newItem: Setoran) = oldItem == newItem
        }
    }
}
