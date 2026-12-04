# Wireframe & Alur Navigasi HafalanKu

Dokumen ini merangkum alur navigasi utama dan tata letak setiap layar pada aplikasi **HafalanKu**.

## 1. Alur Navigasi Aplikasi

```
[SplashActivity]
   ├── (Belum login) ──► [LoginActivity] ◄──► [RegisterActivity]
   │                           │
   └── (Sudah login) ──────────┴──► [MainActivity (BottomNavigationView)]
                                        ├── Tab 1: SetoranFragment
                                        │     ├── FAB (+) ──► [FormSetoranActivity (Tambah)]
                                        │     ├── Klik kartu ──► [DetailSetoranActivity]
                                        │     │                     ├── Edit ──► [FormSetoranActivity (Edit)]
                                        │     │                     ├── Hapus (Dialog Konfirmasi)
                                        │     │                     └── Tandai Murajaah (DialogMurajaah)
                                        │     └── Tekan lama ──► Dialog Hapus
                                        ├── Tab 2: MurajaahFragment
                                        │     ├── Klik kartu ──► [DetailSetoranActivity]
                                        │     └── Tombol Selesai ──► DialogMurajaah
                                        └── Tab 3: ProfilFragment
                                              ├── Ringkasan Statistik Hafalan
                                              ├── Pengaturan Pengingat (Switch + TimePicker + Uji Notifikasi)
                                              └── Keluar ──► [LoginActivity]
```

## 2. Sketsa Tata Letak Layar Utama

### A. Tab Setoran (`SetoranFragment`)
```
+-----------------------------------+
| Setoran                           |  <-- MaterialToolbar
+-----------------------------------+
| [🔍 Cari surah, juz, atau catatan]|  <-- SearchView
| [Semua] [Lancar] [Kurang] [Ulang] |  <-- ChipGroup (Filter)
+-----------------------------------+
| +-------------------------------+ |
| | An-Naba' : 1–20      [Lancar] | |  <-- MaterialCardView
| | Juz 30 · 17 Nov 2026          | |
| | 🕒 Murajaah berikutnya: 24 Nov| |
| +-------------------------------+ |
| +-------------------------------+ |
| | Al-Mulk : 1–15 [Kurang lancar]| |
| | Juz 29 · 18 Nov 2026          | |
| | 🕒 Murajaah berikutnya: 21 Nov| |
| +-------------------------------+ |
|                              (+)  |  <-- FAB Tambah
+-----------------------------------+
|  [Setoran]  [Murajaah]  [Profil]  |  <-- BottomNavigationView
+-----------------------------------+
```

### B. Tab Murajaah (`MurajaahFragment`)
```
+-----------------------------------+
| Murajaah                          |
+-----------------------------------+
| Terlambat (1)                     |  <-- Header kategori merah
| +-------------------------------+ |
| | Al-Mulk : 1–15 [Kurang lancar]| |
| | Juz 29                        | |
| | Terlambat 2 hari    [✓ Selesai| |
| +-------------------------------+ |
| Hari ini (1)                      |  <-- Header kategori hijau
| +-------------------------------+ |
| | An-Naba' : 1–20      [Lancar] | |
| | Juz 30                        | |
| | Hari ini            [✓ Selesai| |
| +-------------------------------+ |
+-----------------------------------+
|  [Setoran]  [Murajaah]  [Profil]  |
+-----------------------------------+
```

### C. Tab Profil (`ProfilFragment`)
```
+-----------------------------------+
| Profil                            |
+-----------------------------------+
| +-------------------------------+ |
| | (👤) Abdul Muzakky            | |  <-- Kartu Akun
| |      zakky@email.com          | |
| +-------------------------------+ |
| +-------------------------------+ |
| | Ringkasan Hafalan             | |  <-- Kartu Statistik (Minggu 4)
| |   12 Setoran   |   245 Ayat   | |
| |    8 Lancar    |  2 Murajaah  | |
| +-------------------------------+ |
| +-------------------------------+ |
| | 🔔 Pengingat murajaah   [ON]  | |  <-- Kartu Pengingat
| |    Jam pengingat        05.30 | |
| |    [Kirim notifikasi uji]     | |
| +-------------------------------+ |
| [            Keluar             ] |
|          HafalanKu v1.0.0         |
+-----------------------------------+
|  [Setoran]  [Murajaah]  [Profil]  |
+-----------------------------------+
```
