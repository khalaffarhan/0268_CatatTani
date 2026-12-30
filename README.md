# Catat Tani - Aplikasi Android

Aplikasi untuk membantu Petani mencatat lahan, tanaman, panen, penjualan, dan kegiatan harian, serta membantu Penyuluh memantau data Petani binaannya.

## Fitur

**Umum**
- Daftar akun (Petani atau Penyuluh), login, dan logout

**Petani**
- Kelola lahan, tanaman, panen, penjualan, dan jurnal harian (tambah, lihat, cari, ubah, hapus)
- Pilih Penyuluh pendamping

**Penyuluh**
- Lihat dan cari Petani binaan
- Lihat data lahan, tanaman, panen, penjualan, dan jurnal harian Petani binaan (hanya baca)

## Teknologi

Kotlin, Jetpack Compose, Material 3, Navigation Compose, Retrofit, OkHttp, DataStore

## Struktur

```
app/src/main/java/com/example/frontend/
  data/   API, DTO, repository, penyimpanan token
  di/     penyedia dependensi
  ui/     halaman, ViewModel, navigasi, komponen
  util/   format angka, tanggal, dan token
```

## Cara Menjalankan

1. Jalankan dulu backend Catat Tani: https://github.com/khalaffarhan/0268_API_CatatTani.git
2. Buka proyek ini di Android Studio dan tunggu Gradle Sync selesai.
3. Tekan **Run** pada emulator atau HP dengan minimal Android 7.0 (API 24).

### Alamat server

Diatur lewat `BASE_URL` di `app/build.gradle.kts`.

- **Emulator:** `http://10.0.2.2:3000/` (sudah diatur).
- **HP asli:** ganti dengan IP laptop dan sambungkan ke Wi-Fi yang sama.
- **Release:** wajib memakai HTTPS. `https://example.com/` masih contoh dan harus diganti.

Koneksi `http://` hanya diizinkan pada mode debug, lewat `app/src/debug/AndroidManifest.xml`.
