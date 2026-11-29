package com.hafalanku.app.notifikasi

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.firebase.auth.FirebaseAuth
import com.hafalanku.app.R
import com.hafalanku.app.data.model.Setoran
import com.hafalanku.app.data.repository.SetoranRepository
import com.hafalanku.app.utils.Resource
import com.hafalanku.app.utils.TanggalUtil
import java.util.Date

/**
 * Tugas latar belakang yang dijalankan WorkManager setiap hari.
 * Mengecek hafalan yang jadwal murajaahnya sudah tiba,
 * lalu mengirim satu notifikasi ringkasan.
 */
class PengingatWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val modeUji = inputData.getBoolean(KUNCI_MODE_UJI, false)

        // Belum login: tidak ada data yang bisa dicek
        if (FirebaseAuth.getInstance().currentUser == null) return Result.success()

        val batas = TanggalUtil.akhirHari(Date())
        return when (val hasil = SetoranRepository().ambilJatuhTempo(batas)) {
            is Resource.Success -> {
                kirimNotifikasi(hasil.data, modeUji)
                Result.success()
            }
            // Gagal (misalnya jaringan): coba lagi nanti, maksimal 3 kali
            is Resource.Error -> if (runAttemptCount < 3) Result.retry() else Result.failure()
            is Resource.Loading -> Result.success()
        }
    }

    private fun kirimNotifikasi(daftar: List<Setoran>, modeUji: Boolean) {
        val context = applicationContext

        if (daftar.isEmpty()) {
            // Mode uji tetap mengirim notifikasi supaya bisa dicek berfungsi
            if (modeUji) {
                NotifikasiHelper.tampilkan(
                    context,
                    context.getString(R.string.notif_uji_judul),
                    context.getString(R.string.notif_uji_kosong)
                )
            }
            return
        }

        val hariIni = Date()
        val jumlahTerlambat = daftar.count { setoran ->
            setoran.jadwalMurajaah?.toDate()?.let { TanggalUtil.selisihHari(hariIni, it) < 0 } == true
        }

        var isi = context.getString(R.string.notif_isi, daftar.size)
        if (jumlahTerlambat > 0) isi += " " + context.getString(R.string.notif_terlambat, jumlahTerlambat)

        // Tampilkan maksimal 5 hafalan di notifikasi
        var rincian = daftar.take(MAKS_DITAMPILKAN).joinToString("\n") { "• ${it.surah} : ${it.rentangAyat}" }
        if (daftar.size > MAKS_DITAMPILKAN) {
            rincian += "\n" + context.getString(R.string.notif_lainnya, daftar.size - MAKS_DITAMPILKAN)
        }

        NotifikasiHelper.tampilkan(
            context,
            context.getString(R.string.notif_judul),
            isi,
            "$isi\n\n$rincian"
        )
    }

    companion object {
        const val KUNCI_MODE_UJI = "mode_uji"
        private const val MAKS_DITAMPILKAN = 5
    }
}
