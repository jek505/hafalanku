# Struktur Data Cloud Firestore — HafalanKu

Aplikasi **HafalanKu** menggunakan **Cloud Firestore** sebagai basis data utama dengan dukungan *offline persistence* bawaan.

## 1. Koleksi `users`

Menyimpan profil dasar akun yang terdaftar melalui Firebase Authentication.
- **Document ID:** `uid` pengguna dari Firebase Auth.

| Field | Tipe | Keterangan |
|---|---|---|
| `uid` | `String` | ID unik pengguna (sama dengan Document ID) |
| `nama` | `String` | Nama lengkap pengguna (minimal 3 karakter) |
| `email` | `String` | Alamat email akun |
| `createdAt` | `Timestamp` | Waktu pembuatan akun (`FieldValue.serverTimestamp()`) |

## 2. Koleksi `setoran`

Menyimpan seluruh catatan setoran hafalan dan jadwal murajaah milik pengguna.
- **Document ID:** Auto-generated ID oleh Firestore.

| Field | Tipe | Wajib | Keterangan |
|---|---|---|---|
| `userId` | `String` | Ya | UID pemilik data (`request.auth.uid`) |
| `nomorSurah` | `Int` | Ya | Nomor surah 1–114 |
| `surah` | `String` | Ya | Nama surah (contoh: `"An-Naba'"`) |
| `ayatAwal` | `Int` | Ya | Nomor ayat awal (≥ 1) |
| `ayatAkhir` | `Int` | Ya | Nomor ayat akhir (≥ `ayatAwal`, ≤ jumlah ayat surah) |
| `juz` | `Int` | Ya | Nomor juz 1–30 |
| `tanggalSetoran` | `Timestamp` | Ya | Tanggal setoran (jam 00:00 waktu lokal) |
| `status` | `String` | Ya | Salah satu dari: `"LANCAR"`, `"KURANG_LANCAR"`, `"ULANG"` |
| `catatan` | `String` | Tidak | Catatan tambahan (maksimal 200 karakter) |
| `jadwalMurajaah` | `Timestamp` | Ya | Tanggal jadwal murajaah berikutnya |
| `jumlahMurajaah` | `Int` | Ya | Berapa kali hafalan ini sudah dimurajaah (default `0`) |
| `terakhirMurajaah` | `Timestamp?` | Tidak | Waktu terakhir ditandai selesai murajaah (`null` jika belum pernah) |
| `createdAt` | `Timestamp` | Ya | Waktu pencatatan pertama (`@ServerTimestamp`) |

### Contoh Dokumen JSON
```json
{
  "userId": "a1b2c3d4e5",
  "nomorSurah": 78,
  "surah": "An-Naba'",
  "ayatAwal": 1,
  "ayatAkhir": 20,
  "juz": 30,
  "tanggalSetoran": "2026-11-17T00:00:00+07:00",
  "status": "LANCAR",
  "catatan": "Lancar, perhatikan mad di ayat 14",
  "jadwalMurajaah": "2026-11-24T00:00:00+07:00",
  "jumlahMurajaah": 1,
  "terakhirMurajaah": "2026-11-24T06:15:00+07:00",
  "createdAt": "2026-11-17T05:45:00+07:00"
}
```

## 3. Aturan Keamanan (`firestore.rules`)

1. Setiap pengguna hanya dapat membaca dan mengubah dokumen pada `users/{userId}` miliknya sendiri.
2. Pada koleksi `setoran/{setoranId}`, operasi `read`, `create`, `update`, dan `delete` dibatasi hanya untuk pengguna yang sudah login dan memiliki `userId == request.auth.uid`.
3. Validasi sisi server memeriksa `nomorSurah` (1–114), `ayatAwal` (≥ 1), `ayatAkhir` (≥ `ayatAwal`), `juz` (1–30), serta nilai `status` yang sah.

## 4. Penyimpanan Lokal (`SharedPreferences`)

Untuk pengaturan pengingat harian, aplikasi menyimpan data ringan di perangkat melalui `PengaturanPengingat` (`pengaturan_pengingat`):
- `aktif` (`Boolean`, default `false`)
- `jam` (`Int`, default `5`)
- `menit` (`Int`, default `30`)
