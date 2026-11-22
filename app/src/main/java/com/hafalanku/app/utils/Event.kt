package com.hafalanku.app.utils

/**
 * Pembungkus hasil yang hanya boleh diproses SEKALI,
 * misalnya pesan "Setoran dihapus".
 * Tanpa ini, pesan akan muncul lagi setiap layar diputar,
 * karena LiveData mengirim ulang nilai terakhirnya.
 */
class Event<out T>(private val isi: T) {

    private var sudahDitangani = false

    fun ambilJikaBelum(): T? =
        if (sudahDitangani) {
            null
        } else {
            sudahDitangani = true
            isi
        }
}
