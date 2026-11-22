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
| 4 | Halaman detail dan navigasi (BottomNavigationView) | 🟡 Navigasi siap, detail Minggu 3 |
| 5 | Notifikasi lokal terjadwal untuk pengingat murajaah | ⏳ Minggu 3 |
| 6 | UI Material Design + loading/empty/error state | 🟡 Daftar setoran selesai |
| 7 | Validasi input dan penanganan error jaringan | 🟡 Form auth & setoran selesai |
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
│   ├── murajaah/       # Jadwal murajaah
│   └── profil/         # Profil & logout
└── utils/              # Resource, Event, Validator, TanggalUtil, SetoranFilter, FirebaseErrorMapper
```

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
