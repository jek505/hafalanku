package com.hafalanku.app.ui.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.hafalanku.app.R
import com.hafalanku.app.data.model.User
import com.hafalanku.app.databinding.ItemSantriBinding

class SantriAdapter(
    private val onKlik: (User) -> Unit
) : ListAdapter<User, SantriAdapter.ViewHolder>(DIFF) {

    inner class ViewHolder(private val binding: ItemSantriBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(santri: User) {
            val ctx = binding.root.context
            binding.tvInisialSantri.text = santri.inisial
            binding.tvNamaSantri.text = santri.nama.ifBlank { ctx.getString(R.string.admin_santri_default_nama) }
            binding.tvEmailSantri.text = santri.email
            binding.root.setOnClickListener { onKlik(santri) }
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
