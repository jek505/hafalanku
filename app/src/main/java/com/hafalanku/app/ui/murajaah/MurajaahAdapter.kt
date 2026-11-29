package com.hafalanku.app.ui.murajaah

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.hafalanku.app.R
import com.hafalanku.app.data.model.Setoran
import com.hafalanku.app.databinding.ItemJudulJadwalBinding
import com.hafalanku.app.databinding.ItemMurajaahBinding
import com.hafalanku.app.utils.JadwalUtil
import com.hafalanku.app.viewmodel.MurajaahItem

/**
 * Adapter dengan DUA jenis tampilan:
 * 1. Judul kelompok (Terlambat / Hari ini / Akan datang)
 * 2. Kartu hafalan dengan tombol "Selesai"
 */
class MurajaahAdapter(
    private val onKlik: (Setoran) -> Unit,
    private val onSelesai: (Setoran) -> Unit
) : ListAdapter<MurajaahItem, RecyclerView.ViewHolder>(DIFF) {

    override fun getItemViewType(position: Int): Int = when (getItem(position)) {
        is MurajaahItem.Judul -> TIPE_JUDUL
        is MurajaahItem.Hafalan -> TIPE_HAFALAN
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TIPE_JUDUL) {
            JudulViewHolder(ItemJudulJadwalBinding.inflate(inflater, parent, false))
        } else {
            HafalanViewHolder(ItemMurajaahBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is MurajaahItem.Judul -> (holder as JudulViewHolder).bind(item)
            is MurajaahItem.Hafalan -> (holder as HafalanViewHolder).bind(item)
        }
    }

    class JudulViewHolder(private val binding: ItemJudulJadwalBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: MurajaahItem.Judul) {
            val context = binding.root.context
            binding.tvJudul.text = context.getString(
                R.string.format_judul_kelompok, context.getString(item.kategori.judul), item.jumlah
            )
            binding.tvJudul.setTextColor(ContextCompat.getColor(context, item.kategori.warna))
        }
    }

    inner class HafalanViewHolder(private val binding: ItemMurajaahBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: MurajaahItem.Hafalan) {
            val context = binding.root.context
            val setoran = item.setoran
            val status = setoran.statusKelancaran

            binding.tvSurah.text = context.getString(
                R.string.format_surah_ayat, setoran.surah, setoran.rentangAyat
            )
            binding.tvInfo.text = context.getString(R.string.format_juz, setoran.juz)

            binding.tvStatus.setText(status.label)
            binding.tvStatus.setTextColor(ContextCompat.getColor(context, status.warna))
            binding.tvStatus.backgroundTintList =
                ColorStateList.valueOf(ContextCompat.getColor(context, status.warnaLatar))

            binding.tvWaktu.text = JadwalUtil.teksWaktu(context, item.selisihHari)
            binding.tvWaktu.setTextColor(ContextCompat.getColor(context, item.kategori.warna))

            binding.root.setOnClickListener { onKlik(setoran) }
            binding.btnSelesai.setOnClickListener { onSelesai(setoran) }
        }
    }

    companion object {
        private const val TIPE_JUDUL = 0
        private const val TIPE_HAFALAN = 1

        private val DIFF = object : DiffUtil.ItemCallback<MurajaahItem>() {
            override fun areItemsTheSame(lama: MurajaahItem, baru: MurajaahItem) = lama.kunci == baru.kunci
            override fun areContentsTheSame(lama: MurajaahItem, baru: MurajaahItem) = lama == baru
        }
    }
}
