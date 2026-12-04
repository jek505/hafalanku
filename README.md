# HafalanKu

**Aplikasi Pencatatan Setoran dan Penjadwalan Murajaah Hafalan Al-Qur'an Berbasis Android**

Proyek UAS Pemrograman Mobile — **Abdul Muzakky (NIM 230170050)**

HafalanKu membantu penghafal Al-Qur'an mencatat setoran hafalan (surah, ayat, juz, status kelancaran), memantau ringkasan progres hafalan, dan menjadwalkan murajaah secara otomatis berdasarkan tingkat kelancaran, lengkap dengan notifikasi pengingat harian.

## Progres Fitur

| No | Fitur | Status |
|---|---|---|
| 1 | Autentikasi (registrasi, login, sesi tersimpan, logout) | ✅ Minggu 1 |
| 2 | CRUD data Setoran dengan Firestore (real-time, bisa offline) | ✅ Minggu 2 |
| 3 | Pencarian (surah, juz, catatan) dan filter status | ✅ Minggu 2 |
| 4 | Halaman detail dan navigasi (`BottomNavigationView`) | ✅ Minggu 3 |
| 5 | Notifikasi lokal terjadwal (`WorkManager`) + izin runtime | ✅ Minggu 3 |
| 6 | UI Material Design 3 + loading/empty/error state + dark mode | ✅ Minggu 3 |
| 7 | Validasi input dan penanganan error jaringan | ✅ Minggu 3 |
| 8 | Ringkasan statistik hafalan, Unit Test, ProGuard, Signed APK & GitHub Releases | ✅ Minggu 4 |

## Teknologi

| Komponen | Teknologi |
|---|---|
| Bahasa | Kotlin |
| UI | XML + Material Design 3 + ViewBinding |
| Arsitektur | MVVM (Activity/Fragment → ViewModel → Repository) |
| Backend | Firebase Authentication + Cloud Firestore |
| Penjadwalan & Notifikasi | AndroidX WorkManager + NotificationCompat |
| Async | Kotlin Coroutines + Flow |
| Pengujian | JUnit 4 (Unit Test logika jadwal, filter, surah, tanggal) |
| Version Control | Git + GitHub (`github.com/jek505/hafalanku`) |

## Struktur Proyek

```
app/src/main/java/com/hafalanku/app/
├── data/
│   ├── model/          # User, Setoran, StatusKelancaran, KategoriJadwal, DataSurah
│   └── repository/     # AuthRepository, SetoranRepository
├── viewmodel/          # Auth, Setoran, FormSetoran, DetailSetoran, Murajaah, Profil + UiState
├── ui/
│   ├── splash/         # Cek sesi login
│   ├── auth/           # Login & Register
│   ├── main/           # MainActivity + BottomNavigationView
│   ├── setoran/        # Daftar setoran + adapter RecyclerView
│   ├── form/           # Form tambah/edit/hapus setoran
│   ├── detail/         # Halaman detail setoran
│   ├── common/         # Dialog murajaah (dipakai bersama)
│   ├── murajaah/       # Jadwal murajaah (terlambat, hari ini, akan datang)
│   └── profil/         # Profil, statistik hafalan, pengaturan pengingat & logout
├── notifikasi/         # WorkManager, channel, izin runtime, pengaturan pengingat
└── utils/              # Resource, Event, Validator, TanggalUtil, JadwalUtil, SetoranFilter, FirebaseErrorMapper
```

## Cara Kerja Jadwal Murajaah

| Status | Jadwal setelah setoran | Setelah murajaah ke-n |
|---|---|---|
| Lancar | +7 hari | +7, 14, 21, lalu 28 hari (pengulangan berjarak) |
| Kurang lancar | +3 hari | +3 hari |
| Perlu diulang | +1 hari | +1 hari |

Pengingat harian dikirim lewat notifikasi lokal pada jam yang dipilih pengguna (default `05.30`).

## Dokumentasi

- [Wireframe & Alur Navigasi](docs/wireframe.md)
- [Struktur Data Firestore](docs/struktur-data.md)
- [Checklist Pengujian Akhir](docs/CHECKLIST-PENGUJIAN.md)
- [Panduan Tahap Final (Minggu 4)](PANDUAN-MINGGU-4.md)

## Pengujian (Unit Test)

Jalankan pengujian otomatis untuk memverifikasi logika 114 surah, penjadwalan murajaah, pencarian/filter, dan perhitungan statistik:

```bash
./gradlew test
```

## Unduh APK (Rilis)

Berkas APK rilis yang sudah ditandatangani (*Signed Release APK*) tersedia pada halaman **GitHub Releases** repositori ini (`v1.0.0`).

## Cara Menjalankan dari Kode Sumber

1. Clone repositori ini dan buka dengan Android Studio:
   ```bash
   git clone https://github.com/jek505/hafalanku.git
   ```
2. Buat proyek di [Firebase Console](https://console.firebase.google.com), daftarkan aplikasi Android dengan package `com.hafalanku.app`.
3. Unduh `google-services.json` dan letakkan di folder `app/`.
4. Aktifkan **Authentication → Email/Password** dan **Cloud Firestore**.
5. Salin isi `firestore.rules` ke tab **Rules** di Firestore lalu klik **Publish**.
6. Jalankan aplikasi di emulator atau perangkat Android (minimal Android 7.0 / API 24).
