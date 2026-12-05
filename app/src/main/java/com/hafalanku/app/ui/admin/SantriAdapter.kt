package com.hafalanku.app.ui.admin

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.hafalanku.app.data.model.User
import com.hafalanku.app.databinding.ItemSantriBinding

class SantriAdapter(
    private val onKlikSantri: (User) -> Unit,
    private val onSetujuiAkun: (User) -> Unit,
    private val onTolakAkun: (User) -> Unit,
    private val onResetPassword: (User) -> Unit,
    private val onHapusAkun: (User) -> Unit
) : ListAdapter<User, SantriAdapter.ViewHolder>(DIFF) {

    private var setoranMenungguMap: Map<String, Int> = emptyMap()

    fun perbaruiJumlahSetoranMenunggu(map: Map<String, Int>) {
        setoranMenungguMap = map
        notifyDataSetChanged()
    }

    inner class ViewHolder(private val binding: ItemSantriBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(santri: User) {
            binding.tvAvatarSantri.text = santri.inisial
            binding.tvNamaSantri.text = santri.nama.ifBlank { "Tanpa Nama" }
            binding.tvEmailSantri.text = santri.email

            when {
                santri.isMenunggu -> {
                    binding.tvBadgeStatusAkun.text = "Menunggu Persetujuan"
                    binding.tvBadgeStatusAkun.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FFF3CD"))
                    binding.tvBadgeStatusAkun.setTextColor(Color.parseColor("#856404"))
                    binding.layoutAksiPersetujuanAkun.visibility = View.VISIBLE
                    binding.btnTolakAkun.visibility = View.VISIBLE
                    binding.btnTolakAkun.text = "Tolak"
                    binding.layoutAksiSantriAktif.visibility = View.GONE
                }
                santri.isDitolak -> {
                    binding.tvBadgeStatusAkun.text = "Ditolak"
                    binding.tvBadgeStatusAkun.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#F8D7DA"))
                    binding.tvBadgeStatusAkun.setTextColor(Color.parseColor("#842029"))
                    binding.layoutAksiPersetujuanAkun.visibility = View.VISIBLE
                    binding.btnTolakAkun.visibility = View.VISIBLE
                    binding.btnTolakAkun.text = "Hapus Spam"
                    binding.layoutAksiSantriAktif.visibility = View.GONE
                }
                else -> {
                    binding.tvBadgeStatusAkun.text = "Akun Aktif"
                    binding.tvBadgeStatusAkun.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#D1E7DD"))
                    binding.tvBadgeStatusAkun.setTextColor(Color.parseColor("#0F5132"))
                    binding.layoutAksiPersetujuanAkun.visibility = View.GONE
                    // Tombol kelola akun dipindahkan ke halaman detail akun santri
                    binding.layoutAksiSantriAktif.visibility = View.GONE
                }
            }

            val jumlahMenunggu = setoranMenungguMap[santri.uid] ?: 0
            if (jumlahMenunggu > 0) {
                binding.tvBadgeSetoranMenunggu.visibility = View.VISIBLE
                binding.tvBadgeSetoranMenunggu.text = "$jumlahMenunggu setoran baru"
                binding.tvBadgeSetoranMenunggu.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#D97706"))
            } else {
                binding.tvBadgeSetoranMenunggu.visibility = View.GONE
            }

            binding.root.setOnClickListener { onKlikSantri(santri) }
            binding.btnSetujuiAkun.setOnClickListener { onSetujuiAkun(santri) }
            binding.btnTolakAkun.setOnClickListener { onTolakAkun(santri) }
            binding.btnResetPassword.setOnClickListener { onResetPassword(santri) }
            binding.btnHapusSantri.setOnClickListener { onHapusAkun(santri) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSantriBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<User>() {
            override fun areItemsTheSame(oldItem: User, newItem: User) = oldItem.uid == newItem.uid
            override fun areContentsTheSame(oldItem: User, newItem: User) = oldItem == newItem
        }
    }
}
