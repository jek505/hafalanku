# HafalanKu

**Aplikasi Pencatatan Setoran dan Penjadwalan Murajaah Hafalan Al-Qur'an Berbasis Android**

Proyek UAS Mobile Programming.

HafalanKu membantu penghafal Al-Qur'an mencatat setoran hafalan
(surah, ayat, juz, status kelancaran) dan menjadwalkan murajaah
secara otomatis berdasarkan tingkat kelancaran, lengkap dengan
notifikasi pengingat.

## Progres Fitur

| No | Fitur | Status |
|---|---|---|
| 1 | Autentikasi (registrasi, login, sesi tersimpan, logout) | ✅ Minggu 1 |
| 2 | CRUD data Setoran dengan Firestore (real-time, bisa offline) | ✅ Minggu 2 |
| 3 | Pencarian (surah, juz, catatan) dan filter status | ✅ Minggu 2 |
| 4 | Halaman detail dan navigasi (BottomNavigationView) | ✅ Minggu 3 |
| 5 | Notifikasi lokal terjadwal (WorkManager) + izin runtime | ✅ Minggu 3 |
| 6 | UI Material Design + loading/empty/error state + dark mode | ✅ Minggu 3 |
| 7 | Validasi input dan penanganan error jaringan | ✅ Minggu 3 |
| 8 | Signed APK + GitHub Releases | ⏳ Minggu 4 |

## Teknologi

| Komponen | Teknologi |
|---|---|
| Bahasa | Kotlin |
| UI | XML + Material Design 3 + ViewBinding |
| Arsitektur | MVVM (Activity/Fragment → ViewModel → Repository) |
| Backend | Firebase Authentication + Cloud Firestore |
| Async | Kotlin Coroutines |
| Version control | Git + GitHub |

## Struktur Proyek

```
app/src/main/java/com/hafalanku/app/
├── data/
│   ├── model/          # User, Setoran, StatusKelancaran, DataSurah
│   └── repository/     # AuthRepository, SetoranRepository
├── viewmodel/          # Auth, Setoran, FormSetoran + UiState
├── ui/
│   ├── splash/         # Cek sesi login
│   ├── auth/           # Login & Register
│   ├── main/           # MainActivity + BottomNavigation
│   ├── setoran/        # Daftar setoran + adapter RecyclerView
│   ├── form/           # Form tambah/edit/hapus setoran
│   ├── detail/         # Halaman detail setoran
│   ├── common/         # Dialog murajaah (dipakai bersama)
│   ├── murajaah/       # Jadwal murajaah (terlambat, hari ini, akan datang)
│   └── profil/         # Profil & logout
├── notifikasi/         # WorkManager, channel, izin, pengaturan pengingat
└── utils/              # Resource, Event, Validator, TanggalUtil, SetoranFilter, FirebaseErrorMapper
```

## Cara Kerja Jadwal Murajaah

| Status | Jadwal setelah setoran | Setelah murajaah ke-n |
|---|---|---|
| Lancar | +7 hari | +7, 14, 21, lalu 28 hari (makin jarang) |
| Kurang lancar | +3 hari | +3 hari |
| Perlu diulang | +1 hari | +1 hari |

Pengingat harian dikirim lewat notifikasi lokal pada jam yang dipilih pengguna (default 05.30).

## Dokumentasi

- [Wireframe](docs/wireframe.md)
- [Struktur Data Firestore](docs/struktur-data.md)

## Cara Menjalankan

1. Clone repository ini dan buka dengan Android Studio.
2. Buat project di [Firebase Console](https://console.firebase.google.com),
   daftarkan aplikasi Android dengan package `com.hafalanku.app`.
3. Unduh `google-services.json` dan letakkan di folder `app/`.
4. Aktifkan **Authentication → Email/Password** dan **Cloud Firestore**.
5. Salin isi `firestore.rules` ke tab **Rules** di Firestore.
6. Jalankan aplikasi di emulator atau perangkat (min. Android 7.0).
