# Wireframe HafalanKu

Alur navigasi:

```
Splash ──(belum login)──> Login <──> Register
   │                        │
   └──(sudah login)──> Main (Bottom Navigation)
                          ├── Setoran ──> Detail Setoran ──> Form Edit
                          │      └──(+)──> Form Tambah
                          ├── Murajaah
                          └── Profil ──(logout)──> Login
```

## 1. Login

```
┌───────────────────────────┐
│          [ LOGO ]         │
│     Assalamu'alaikum      │
│ Masuk untuk melanjutkan…  │
│ ┌───────────────────────┐ │
│ │ Email                 │ │
│ └───────────────────────┘ │
│ ┌───────────────────────┐ │
│ │ Password          👁  │ │
│ └───────────────────────┘ │
│ ┌───────────────────────┐ │
│ │        MASUK          │ │
│ └───────────────────────┘ │
│  Belum punya akun? Daftar │
└───────────────────────────┘
```

## 2. Register

```
┌───────────────────────────┐
│ Buat Akun                 │
│ Mulai catat hafalanmu     │
│ [ Nama lengkap          ] │
│ [ Email                 ] │
│ [ Password           👁 ] │
│ [ Konfirmasi password 👁 ] │
│ [         DAFTAR        ] │
│  Sudah punya akun? Masuk  │
└───────────────────────────┘
```

## 3. Daftar Setoran (tab Setoran)

```
┌───────────────────────────┐
│ Setoran                   │
│ [🔍 Cari surah...       ] │
│ (Semua)(Juz 30)(Lancar)…  │
│ ┌───────────────────────┐ │
│ │ An-Naba' 1–20         │ │
│ │ Juz 30 · 10 Nov 2026  │ │
│ │ ● Lancar              │ │
│ └───────────────────────┘ │
│ ┌───────────────────────┐ │
│ │ An-Nazi'at 1–15       │ │
│ │ Juz 30 · 12 Nov 2026  │ │
│ │ ● Kurang lancar       │ │
│ └───────────────────────┘ │
│                     [ + ] │
├───────────────────────────┤
│ 📖Setoran ⏰Murajaah 👤Profil│
└───────────────────────────┘
Empty state: ikon + "Belum ada setoran"
```

## 4. Form Tambah / Edit Setoran

```
┌───────────────────────────┐
│ ← Tambah Setoran          │
│ [ Surah            ▼ ]    │
│ [ Ayat awal ] [ Ayat akhir]│
│ [ Juz              ▼ ]    │
│ [ Tanggal setoran  📅 ]   │
│ Status kelancaran:        │
│ (●Lancar)(○Kurang)(○Ulang)│
│ [ Catatan               ] │
│ [         SIMPAN        ] │
└───────────────────────────┘
```

## 5. Detail Setoran

```
┌───────────────────────────┐
│ ← Detail Setoran   ✏️  🗑  │
│ An-Naba' : 1–20           │
│ Juz 30                    │
│ Disetor: 10 Nov 2026      │
│ Status : Lancar           │
│ Murajaah berikutnya:      │
│ 17 Nov 2026               │
│ Catatan: ...              │
└───────────────────────────┘
Hapus → dialog konfirmasi
```

## 6. Jadwal Murajaah (tab Murajaah)

```
┌───────────────────────────┐
│ Murajaah                  │
│ Hari ini                  │
│ ┌───────────────────────┐ │
│ │ An-Nazi'at 1–15  ⏰    │ │
│ └───────────────────────┘ │
│ Akan datang               │
│ ┌───────────────────────┐ │
│ │ An-Naba' 1–20         │ │
│ │ 17 Nov 2026           │ │
│ └───────────────────────┘ │
└───────────────────────────┘
```

## 7. Profil (tab Profil)

```
┌───────────────────────────┐
│ Profil                    │
│ ┌───────────────────────┐ │
│ │ 👤 Nama Pengguna      │ │
│ │    email@contoh.com   │ │
│ └───────────────────────┘ │
│ [        KELUAR         ] │
└───────────────────────────┘
Keluar → dialog konfirmasi
```
