package com.hafalanku.app.ui.admin

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.hafalanku.app.R
import com.hafalanku.app.data.model.Setoran
import com.hafalanku.app.databinding.ItemAdminSetoranBinding
import com.hafalanku.app.utils.TanggalUtil

/**
 * Adapter untuk menampilkan daftar setoran santri pada layar Admin
 * dengan badge status berwarna dan tampilan catatan yang rapi.
 */
class AdminSetoranAdapter : ListAdapter<Setoran, AdminSetoranAdapter.ViewHolder>(DIFF) {

    inner class ViewHolder(private val binding: ItemAdminSetoranBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Setoran) {
            val ctx = binding.root.context
            val rentangAyat = if (item.ayatAwal == item.ayatAkhir) {
                "${item.ayatAwal}"
            } else {
                "${item.ayatAwal}–${item.ayatAkhir}"
            }

            binding.tvSurahAyat.text = ctx.getString(R.string.format_surah_ayat, item.surah, rentangAyat)

            val tanggalTeks = TanggalUtil.format(item.tanggalSetoran)
            binding.tvJuzTanggal.text = ctx.getString(R.string.format_juz_tanggal, item.juz, tanggalTeks)

            val jadwalTeks = TanggalUtil.format(item.jadwalMurajaah)
            binding.tvMurajaahAdmin.text = ctx.getString(
                R.string.admin_format_murajaah,
                jadwalTeks,
                item.jumlahMurajaah
            )

            if (item.catatan.isNotBlank()) {
                binding.tvCatatanAdmin.visibility = View.VISIBLE
                binding.tvCatatanAdmin.text = ctx.getString(R.string.admin_format_catatan, item.catatan)
            } else {
                binding.tvCatatanAdmin.visibility = View.GONE
            }

            val status = item.statusKelancaran
            binding.tvBadgeStatus.text = ctx.getString(status.label)
            binding.tvBadgeStatus.setTextColor(ContextCompat.getColor(ctx, status.warna))
            binding.tvBadgeStatus.backgroundTintList =
                ColorStateList.valueOf(ContextCompat.getColor(ctx, status.warnaLatar))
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
