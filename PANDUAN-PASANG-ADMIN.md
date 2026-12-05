# Panduan Pemasangan Paket Pembaruan Admin HafalanKu

Salin seluruh isi folder `HafalanKu-Admin-Verifikasi/` ke folder root proyek `Hafalanku/` dan timpa (replace) file yang sama.

## 1. Publish Aturan Firestore (`firestore.rules`)
Salin isi `firestore.rules` ke **Firebase Console → Cloud Firestore → Rules**, lalu klik **Publish**.

## 2. Penyambungan Singkat di Sisi Santri

### A. `Setoran.kt`
Pastikan ada `import com.google.firebase.firestore.Exclude`, lalu tambahkan 2 properti di konstruktor `data class Setoran(...)`:
```kotlin
val statusVerifikasi: String = VERIFIKASI_DISETUJUI,
val catatanAdmin: String = "",
```
Tambahkan properti pembantu & companion object di dalam badan `Setoran { ... }`:
```kotlin
@get:Exclude
val isTerverifikasi: Boolean
    get() = statusVerifikasi.equals(VERIFIKASI_DISETUJUI, ignoreCase = true) || statusVerifikasi.isBlank()

@get:Exclude
val isMenungguVerifikasi: Boolean
    get() = statusVerifikasi.equals(VERIFIKASI_MENUNGGU, ignoreCase = true)

@get:Exclude
val isDitolakAdmin: Boolean
    get() = statusVerifikasi.equals(VERIFIKASI_DITOLAK, ignoreCase = true)

companion object {
    const val VERIFIKASI_MENUNGGU = "MENUNGGU"
    const val VERIFIKASI_DISETUJUI = "DISETUJUI"
    const val VERIFIKASI_DITOLAK = "DITOLAK"
}
```

### B. `AuthRepository.kt`
Di fungsi `register(...)`, tambahkan `"statusAkun" to User.STATUS_MENUNGGU` saat menyimpan ke koleksi `users`, lalu panggil `auth.signOut()` tepat setelah `.set(dataUser).await()`.

### C. `RegisterActivity.kt`
Saat registrasi berhasil, tampilkan dialog:
```kotlin
MaterialAlertDialogBuilder(this)
    .setTitle("Pendaftaran Berhasil")
    .setMessage("Akun kamu sedang menunggu persetujuan Admin untuk mencegah spam. Silakan coba masuk kembali setelah akun disetujui.")
    .setCancelable(false)
    .setPositiveButton("Ke Halaman Masuk") { _, _ ->
        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
    .show()
```

### D. `LoginActivity.kt` & `SplashActivity.kt`
Periksa `val profil = AdminRepository().ambilProfilPengguna(uid)`:
- Jika `profil?.isAdmin == true` → buka `AdminMainActivity`.
- Jika `profil == null || profil.isMenunggu || profil.isDitolak` → panggil `FirebaseAuth.getInstance().signOut()`, lalu tampilkan dialog status akun (di `LoginActivity`) atau arahkan ke `LoginActivity` (di `SplashActivity`).
- Selain itu → buka `MainActivity`.

### E. `SetoranRepository.kt` / `FormSetoranViewModel.kt`
Saat santri menambah setoran baru, isi:
```kotlin
statusVerifikasi = Setoran.VERIFIKASI_MENUNGGU,
catatanAdmin = ""
```

### F. `ProfilViewModel.kt` & `MurajaahViewModel.kt`
Tambahkan `.filter { it.isTerverifikasi }` sebelum menghitung statistik dan mengelompokkan jadwal murajaah agar setoran yang belum disetujui/ditolak tidak ikut terhitung.
