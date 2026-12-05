package com.hafalanku.app.data.model

/**
 * Data 114 surah beserta jumlah ayatnya (mushaf standar, total 6.236 ayat) dan juz awalnya.
 * Dipakai untuk pilihan surah di form dan untuk validasi nomor ayat & juz otomatis.
 */
data class Surah(
    val nomor: Int,
    val nama: String,
    val jumlahAyat: Int,
    val defaultJuz: Int = 30
) {
    /** Teks yang tampil di dropdown, contoh: "78. An-Naba'" */
    val label: String get() = "$nomor. $nama"
}

object DataSurah {

    val semua: List<Surah> = listOf(
        Surah(1, "Al-Fatihah", 7, 1),
        Surah(2, "Al-Baqarah", 286, 1),
        Surah(3, "Ali 'Imran", 200, 3),
        Surah(4, "An-Nisa'", 176, 4),
        Surah(5, "Al-Ma'idah", 120, 6),
        Surah(6, "Al-An'am", 165, 7),
        Surah(7, "Al-A'raf", 206, 8),
        Surah(8, "Al-Anfal", 75, 9),
        Surah(9, "At-Taubah", 129, 10),
        Surah(10, "Yunus", 109, 11),
        Surah(11, "Hud", 123, 11),
        Surah(12, "Yusuf", 111, 12),
        Surah(13, "Ar-Ra'd", 43, 13),
        Surah(14, "Ibrahim", 52, 13),
        Surah(15, "Al-Hijr", 99, 14),
        Surah(16, "An-Nahl", 128, 14),
        Surah(17, "Al-Isra'", 111, 15),
        Surah(18, "Al-Kahf", 110, 15),
        Surah(19, "Maryam", 98, 16),
        Surah(20, "Taha", 135, 16),
        Surah(21, "Al-Anbiya'", 112, 17),
        Surah(22, "Al-Hajj", 78, 17),
        Surah(23, "Al-Mu'minun", 118, 18),
        Surah(24, "An-Nur", 64, 18),
        Surah(25, "Al-Furqan", 77, 18),
        Surah(26, "Asy-Syu'ara'", 227, 19),
        Surah(27, "An-Naml", 93, 19),
        Surah(28, "Al-Qasas", 88, 20),
        Surah(29, "Al-'Ankabut", 69, 20),
        Surah(30, "Ar-Rum", 60, 21),
        Surah(31, "Luqman", 34, 21),
        Surah(32, "As-Sajdah", 30, 21),
        Surah(33, "Al-Ahzab", 73, 21),
        Surah(34, "Saba'", 54, 22),
        Surah(35, "Fatir", 45, 22),
        Surah(36, "Yasin", 83, 22),
        Surah(37, "As-Saffat", 182, 23),
        Surah(38, "Sad", 88, 23),
        Surah(39, "Az-Zumar", 75, 23),
        Surah(40, "Gafir", 85, 24),
        Surah(41, "Fussilat", 54, 24),
        Surah(42, "Asy-Syura", 53, 25),
        Surah(43, "Az-Zukhruf", 89, 25),
        Surah(44, "Ad-Dukhan", 59, 25),
        Surah(45, "Al-Jasiyah", 37, 25),
        Surah(46, "Al-Ahqaf", 35, 26),
        Surah(47, "Muhammad", 38, 26),
        Surah(48, "Al-Fath", 29, 26),
        Surah(49, "Al-Hujurat", 18, 26),
        Surah(50, "Qaf", 45, 26),
        Surah(51, "Az-Zariyat", 60, 26),
        Surah(52, "At-Tur", 49, 27),
        Surah(53, "An-Najm", 62, 27),
        Surah(54, "Al-Qamar", 55, 27),
        Surah(55, "Ar-Rahman", 78, 27),
        Surah(56, "Al-Waqi'ah", 96, 27),
        Surah(57, "Al-Hadid", 29, 27),
        Surah(58, "Al-Mujadilah", 22, 28),
        Surah(59, "Al-Hasyr", 24, 28),
        Surah(60, "Al-Mumtahanah", 13, 28),
        Surah(61, "As-Saff", 14, 28),
        Surah(62, "Al-Jumu'ah", 11, 28),
        Surah(63, "Al-Munafiqun", 11, 28),
        Surah(64, "At-Tagabun", 18, 28),
        Surah(65, "At-Talaq", 12, 28),
        Surah(66, "At-Tahrim", 12, 28),
        Surah(67, "Al-Mulk", 30, 29),
        Surah(68, "Al-Qalam", 52, 29),
        Surah(69, "Al-Haqqah", 52, 29),
        Surah(70, "Al-Ma'arij", 44, 29),
        Surah(71, "Nuh", 28, 29),
        Surah(72, "Al-Jinn", 28, 29),
        Surah(73, "Al-Muzzammil", 20, 29),
        Surah(74, "Al-Muddassir", 56, 29),
        Surah(75, "Al-Qiyamah", 40, 29),
        Surah(76, "Al-Insan", 31, 29),
        Surah(77, "Al-Mursalat", 50, 29),
        Surah(78, "An-Naba'", 40, 30),
        Surah(79, "An-Nazi'at", 46, 30),
        Surah(80, "'Abasa", 42, 30),
        Surah(81, "At-Takwir", 29, 30),
        Surah(82, "Al-Infitar", 19, 30),
        Surah(83, "Al-Mutaffifin", 36, 30),
        Surah(84, "Al-Insyiqaq", 25, 30),
        Surah(85, "Al-Buruj", 22, 30),
        Surah(86, "At-Tariq", 17, 30),
        Surah(87, "Al-A'la", 19, 30),
        Surah(88, "Al-Gasyiyah", 26, 30),
        Surah(89, "Al-Fajr", 30, 30),
        Surah(90, "Al-Balad", 20, 30),
        Surah(91, "Asy-Syams", 15, 30),
        Surah(92, "Al-Lail", 21, 30),
        Surah(93, "Ad-Duha", 11, 30),
        Surah(94, "Asy-Syarh", 8, 30),
        Surah(95, "At-Tin", 8, 30),
        Surah(96, "Al-'Alaq", 19, 30),
        Surah(97, "Al-Qadr", 5, 30),
        Surah(98, "Al-Bayyinah", 8, 30),
        Surah(99, "Az-Zalzalah", 8, 30),
        Surah(100, "Al-'Adiyat", 11, 30),
        Surah(101, "Al-Qari'ah", 11, 30),
        Surah(102, "At-Takasur", 8, 30),
        Surah(103, "Al-'Asr", 3, 30),
        Surah(104, "Al-Humazah", 9, 30),
        Surah(105, "Al-Fil", 5, 30),
        Surah(106, "Quraisy", 4, 30),
        Surah(107, "Al-Ma'un", 7, 30),
        Surah(108, "Al-Kausar", 3, 30),
        Surah(109, "Al-Kafirun", 6, 30),
        Surah(110, "An-Nasr", 3, 30),
        Surah(111, "Al-Lahab", 5, 30),
        Surah(112, "Al-Ikhlas", 4, 30),
        Surah(113, "Al-Falaq", 5, 30),
        Surah(114, "An-Nas", 6, 30)
    )

    /** Batas awal tiap Juz (1..30) dalam mushaf standar: Pair(nomorSurah, ayatAwal) */
    private val BATAS_JUZ: List<Pair<Int, Int>> = listOf(
        1 to 1,     // Juz 1
        2 to 142,   // Juz 2
        2 to 253,   // Juz 3
        3 to 93,    // Juz 4
        4 to 24,    // Juz 5
        4 to 148,   // Juz 6
        5 to 82,    // Juz 7
        6 to 111,   // Juz 8
        7 to 88,    // Juz 9
        8 to 41,    // Juz 10
        9 to 93,    // Juz 11
        11 to 6,    // Juz 12
        12 to 53,   // Juz 13
        15 to 1,    // Juz 14
        17 to 1,    // Juz 15
        18 to 75,   // Juz 16
        21 to 1,    // Juz 17
        23 to 1,    // Juz 18
        25 to 21,   // Juz 19
        27 to 56,   // Juz 20
        29 to 46,   // Juz 21
        33 to 31,   // Juz 22
        36 to 28,   // Juz 23
        39 to 32,   // Juz 24
        41 to 47,   // Juz 25
        46 to 1,    // Juz 26
        51 to 31,   // Juz 27
        58 to 1,    // Juz 28
        67 to 1,    // Juz 29
        78 to 1     // Juz 30
    )

    /** Mengembalikan nomor Juz (1..30) untuk surah dan ayat tertentu */
    fun juzUntukAyat(nomorSurah: Int, nomorAyat: Int): Int {
        val target = nomorSurah * 1000 + nomorAyat.coerceAtLeast(1)
        var juz = 1
        BATAS_JUZ.forEachIndexed { index, (surahMulai, ayatMulai) ->
            if (target >= surahMulai * 1000 + ayatMulai) {
                juz = index + 1
            }
        }
        return juz
    }

    /** Mengembalikan daftar Juz yang valid untuk surah (dan rentang ayat jika diisi) */
    fun daftarJuzUntukSurah(
        nomorSurah: Int,
        ayatAwal: Int? = null,
        ayatAkhir: Int? = null
    ): List<Int> {
        val surah = dariNomor(nomorSurah) ?: return emptyList()
        val awal = (ayatAwal ?: 1).coerceIn(1, surah.jumlahAyat)
        val akhir = (ayatAkhir ?: if (ayatAwal != null) awal else surah.jumlahAyat)
            .coerceIn(awal, surah.jumlahAyat)
        val juzMulai = juzUntukAyat(nomorSurah, awal)
        val juzSelesai = juzUntukAyat(nomorSurah, akhir)
        return (juzMulai..juzSelesai).toList()
    }

    fun dariNomor(nomor: Int): Surah? = semua.getOrNull(nomor - 1)

    fun dariTeks(teks: String): Surah? {
        val bersih = teks.trim()
        if (bersih.isEmpty()) return null

        val nomorDiDepan = Regex("^(\\d+)").find(bersih)?.groupValues?.get(1)?.toIntOrNull()
        if (nomorDiDepan != null) return dariNomor(nomorDiDepan)

        val kunci = normalisasi(bersih)
        return semua.firstOrNull { normalisasi(it.nama) == kunci }
    }

    fun normalisasi(teks: String): String =
        teks.lowercase().filter { it.isLetterOrDigit() }
}
