# Struktur Data Firestore

## Koleksi `users`

ID dokumen = `uid` dari Firebase Authentication.

| Field | Tipe | Keterangan |
|---|---|---|
| uid | string | ID pengguna |
| nama | string | Nama lengkap |
| email | string | Email login |
| createdAt | timestamp | Waktu registrasi |

## Koleksi `setoran` (entitas utama, mulai Minggu 2)

ID dokumen dibuat otomatis oleh Firestore.

| Field | Tipe | Keterangan |
|---|---|---|
| userId | string | Pemilik data (relasi ke `users`) |
| surah | string | Nama surah, contoh "An-Naba'" |
| nomorSurah | number | 1–114 |
| ayatAwal | number | Ayat pertama yang disetor |
| ayatAkhir | number | Ayat terakhir (≥ ayatAwal) |
| juz | number | 1–30 |
| tanggalSetoran | timestamp | Tanggal setoran |
| status | string | `LANCAR`, `KURANG_LANCAR`, `ULANG` |
| catatan | string | Opsional |
| jadwalMurajaah | timestamp | Murajaah berikutnya (dihitung otomatis) |
| createdAt | timestamp | Waktu data dibuat |

Entitas `setoran` memiliki lebih dari 4 atribut selain ID,
sesuai ketentuan 3.2.

## Aturan Penjadwalan Murajaah

| Status | Murajaah berikutnya |
|---|---|
| ULANG | 1 hari setelah setoran |
| KURANG_LANCAR | 3 hari setelah setoran |
| LANCAR | 7 hari setelah setoran |

## Relasi

```
users (1) ────< (banyak) setoran
   uid  ───────────────  userId
```

Keamanan: aturan di `firestore.rules` memastikan setiap pengguna
hanya bisa membaca dan mengubah datanya sendiri.
