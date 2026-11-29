package com.hafalanku.app.ui.common

import android.content.Context
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.hafalanku.app.R
import com.hafalanku.app.data.model.Setoran
import com.hafalanku.app.data.model.StatusKelancaran

/**
 * Dialog saat pengguna menandai hafalan sudah dimurajaah.
 * Pengguna memilih seberapa lancar murajaahnya,
 * dan pilihan itu menentukan jadwal murajaah berikutnya.
 */
object DialogMurajaah {

    fun tampilkan(
        context: Context,
        setoran: Setoran,
        onPilih: (StatusKelancaran) -> Unit
    ) {
        val pilihan = StatusKelancaran.entries
        var indeksTerpilih = pilihan.indexOf(setoran.statusKelancaran)
        val label = pilihan.map { context.getString(it.label) }.toTypedArray()

        MaterialAlertDialogBuilder(context)
            .setTitle(context.getString(R.string.dialog_murajaah_judul, setoran.surah, setoran.rentangAyat))
            .setSingleChoiceItems(label, indeksTerpilih) { _, indeks -> indeksTerpilih = indeks }
            .setNegativeButton(R.string.batal, null)
            .setPositiveButton(R.string.simpan) { _, _ -> onPilih(pilihan[indeksTerpilih]) }
            .show()
    }
}
