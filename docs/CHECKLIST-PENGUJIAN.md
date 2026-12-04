# Checklist Pengujian Akhir (Black-Box Testing) — HafalanKu

Gunakan daftar ini untuk memverifikasi seluruh fungsi sebelum membuat Signed APK dan melampirkan hasil pengujian pada laporan UAS.

| No | Modul | Skenario Pengujian | Hasil yang Diharapkan | Status |
|---|---|---|---|---|
| 1 | Autentikasi | Registrasi akun baru dengan data valid | Akun terbuat di Firebase Auth & dokumen profil tersimpan di Firestore, masuk ke `MainActivity` | [ ] |
| 2 | Autentikasi | Login dengan email/password salah | Muncul pesan error ramah (`Email atau password salah.`) tanpa crash | [ ] |
| 3 | Sesi | Tutup aplikasi lalu buka kembali | `SplashActivity` langsung mengarahkan ke `MainActivity` tanpa login ulang | [ ] |
| 4 | CRUD - Create | Tambah setoran baru (Surah `An-Naba'`, Ayat `1–20`, Juz `30`, Status `Lancar`) | Data tersimpan, muncul real-time di daftar, jadwal murajaah otomatis +7 hari | [ ] |
| 5 | Validasi Form | Isi ayat akhir lebih kecil dari ayat awal atau melebihi jumlah ayat surah | Muncul pesan error validasi di kolom terkait, form tidak dikirim | [ ] |
| 6 | CRUD - Update | Buka detail setoran → Edit catatan/status → Simpan | Data di halaman detail & daftar langsung terbarui | [ ] |
| 7 | CRUD - Delete | Hapus setoran lewat menu Detail atau tekan lama di daftar | Muncul dialog konfirmasi; setelah dikonfirmasi, data terhapus | [ ] |
| 8 | Offline Mode | Matikan internet → tambah/edit setoran → nyalakan internet kembali | Muncul pesan tersimpan di perangkat, lalu otomatis tersinkron saat online | [ ] |
| 9 | Pencarian & Filter | Ketik `"annaba"` atau `"juz 30"`, lalu pilih chip status | Daftar tersaring langsung; jika tidak ada hasil, tampil *empty search state* | [ ] |
| 10 | Jadwal Murajaah | Buka tab Murajaah → klik tombol `Selesai` → pilih status kelancaran | `jumlahMurajaah` bertambah, `jadwalMurajaah` dihitung ulang sesuai interval | [ ] |
| 11 | Notifikasi | Buka tab Profil → aktifkan Pengingat → klik `Kirim notifikasi uji` | Izin `POST_NOTIFICATIONS` diminta (Android 13+), notifikasi muncul, diketuk membuka tab Murajaah | [ ] |
| 12 | Statistik Profil | Tambah atau ubah status setoran → cek kartu Ringkasan Hafalan di Profil | Total setoran, total ayat, jumlah lancar, dan perlu murajaah langsung berubah | [ ] |
| 13 | UI & Rotasi | Aktifkan Dark Mode dan putar layar (portrait ↔ landscape) | Warna tetap terbaca kontras, data & isian form tidak hilang | [ ] |
| 14 | Unit Test | Jalankan `./gradlew test` di terminal Android Studio | Seluruh unit test (`DataSurahTest`, `StatusKelancaranTest`, `SetoranFilterTest`, `TanggalDanJadwalTest`) lulus (BUILD SUCCESSFUL) | [ ] |
| 15 | Release APK | Pasang `HafalanKu-v1.0.0.apk` (Signed Release) di HP Android fisik | Aplikasi terpasang normal, semua fitur CRUD & notifikasi berjalan tanpa error ProGuard/R8 | [ ] |
