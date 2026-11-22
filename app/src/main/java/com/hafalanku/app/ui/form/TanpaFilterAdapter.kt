package com.hafalanku.app.ui.form

import android.content.Context
import android.widget.ArrayAdapter
import android.widget.Filter

/**
 * ArrayAdapter yang TIDAK menyaring isi dropdown.
 *
 * Dipakai untuk dropdown Juz. Tanpa ini, setelah layar diputar
 * dropdown hanya menampilkan satu pilihan (bug umum Exposed Dropdown).
 */
class TanpaFilterAdapter(
    context: Context,
    private val isi: List<String>
) : ArrayAdapter<String>(context, android.R.layout.simple_list_item_1, isi) {

    private val filterKosong = object : Filter() {
        override fun performFiltering(constraint: CharSequence?) =
            FilterResults().apply {
                values = isi
                count = isi.size
            }

        override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
            notifyDataSetChanged()
        }
    }

    override fun getFilter(): Filter = filterKosong
}
