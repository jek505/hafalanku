package com.hafalanku.app.ui.setoran

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.hafalanku.app.R
import com.hafalanku.app.data.model.Setoran
import com.hafalanku.app.databinding.ItemSetoranBinding
import com.hafalanku.app.utils.TanggalUtil

/**
 * Adapter RecyclerView untuk daftar setoran (ketentuan 3.2 - Read).
 *
 * Memakai ListAdapter + DiffUtil: saat data berubah, hanya kartu
 * yang berubah saja yang digambar ulang, jadi lebih ringan dan
 * ada animasi otomatis.
 */
class SetoranAdapter(
    private val onKlik: (Setoran) -> Unit,
    private val onTahan: (Setoran) -> Unit
) : ListAdapter<Setoran, SetoranAdapter.SetoranViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SetoranViewHolder {
        val binding = ItemSetoranBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SetoranViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SetoranViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class SetoranViewHolder(
        private val binding: ItemSetoranBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(setoran: Setoran) {
            val context = binding.root.context
            val status = setoran.statusKelancaran

            binding.tvSurah.text = context.getString(
                R.string.format_surah_ayat, setoran.surah, setoran.rentangAyat
            )
            binding.tvInfo.text = context.getString(
                R.string.format_juz_tanggal, setoran.juz, TanggalUtil.format(setoran.tanggalSetoran)
            )
            if (setoran.isMenungguVerifikasi) {
                binding.tvMurajaah.text = "Menunggu persetujuan Admin"
                binding.tvStatus.text = "Menunggu"
                binding.tvStatus.setTextColor(Color.parseColor("#856404"))
                binding.tvStatus.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FFF3CD"))
            } else {
                binding.tvMurajaah.text = context.getString(
                    R.string.format_murajaah, TanggalUtil.format(setoran.jadwalMurajaah)
                )

                // Label status dengan warna berbeda per tingkat kelancaran
                binding.tvStatus.setText(status.label)
                binding.tvStatus.setTextColor(ContextCompat.getColor(context, status.warna))
                binding.tvStatus.backgroundTintList =
                    ColorStateList.valueOf(ContextCompat.getColor(context, status.warnaLatar))
            }

            binding.root.setOnClickListener { onKlik(setoran) }
            binding.root.setOnLongClickListener {
                onTahan(setoran)
                true
            }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Setoran>() {
            override fun areItemsTheSame(lama: Setoran, baru: Setoran) = lama.id == baru.id
            override fun areContentsTheSame(lama: Setoran, baru: Setoran) = lama == baru
        }
    }
}
