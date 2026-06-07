# Monitoring Sampah Kota Kendari 🗺️🚮

**Monitoring Sampah Kota Kendari** adalah aplikasi dashboard mobile native Android yang dirancang khusus untuk DLHK dalam memantau, menganalisis, dan mengevaluasi kinerja pengelolaan sampah, tingkat kebersihan wilayah kelurahan, serta penanganan tumpukan sampah secara real-time.

Aplikasi ini dibangun menggunakan infrastruktur **Kotlin modern**, **Jetpack Compose (Material 3)**, dan performa arsitektur berbasis komponen reaktif.

---

## 🚀 Fitur Utama (Core Features)

1. **Dashboard & Peta Pemantauan**:
   - Visualisasi sebaran titik tumpukan sampah wilayah menggunakan overlay grafis berbasis GeoJSON/Peta koordinat.
   - Status penanganan aduan (Aduan Masuk, Sedang Diproses, Selesai).

2. **Kinerja Petugas**:
   - Transparansi pelaporan kinerja petugas kebersihan lapangan DLHK.
   - Statistik kepatuhan penjemputan sampah per sektor.

3. **Detail Skor Wilayah**:
   - Ringkasan skor numerik detail tingkat kebersihan jalan dan area wilayah/kelurahan di Kendari.
   - Tombol mitigasi cepat untuk menyelesaikan laporan aduan wilayah secara kolektif.

4. **Ekspor Data Laporan**:
   - Simulasi ekspor data dalam format berkas dokumen PDF/CSV secara instan.

5. **Notifikasi Sistem Terpadu**:
   - Panel tray notifikasi yang diperbarui untuk membaca pesan kritis terkait wilayah/laporan masuk berdesain *high-contrast* gelap.

---

## 🛠️ Stack Teknologi

- **Bahasa**: Kotlin (100% Native)
- **UI Framework**: Jetpack Compose (Material Design 3)
- **Arsitektur**: MVVM (Model-View-ViewModel) + StateFlow (Asynchronous Reactive Data)
- **Sistem Build**: Gradle (Kotlin DSL - `.gradle.kts`)

---

## 📦 Cara Membuka & Menjalankan Project (Local Development)

### Prasyarat (Requirements)
- **Android Studio Jellyfish / Koala** atau versi yang lebih baru.
- **Java Development Kit (JDK) 17**.
- Koneksi internet untuk mengunduh Gradle wrapper & dependensi otomatis.

### Langkah-Langkah:
1. **Unduh Project**:
   Ekspor berkas ZIP project ini dari Google AI Studio, lalu ekstrak ke penyimpanan lokal komputer Anda.
2. **Hubungkan Android Studio**:
   - Buka Android Studio.
   - Pilih menu **File -> Open / Import**.
   - Arahkan ke folder direktori hasil ekstraksi ini, lalu klik **OK**.
3. **Sinkronisasi Gradle**:
   Android Studio akan mengunduh versi Gradle yang sesuai serta mengunduh dependensi otomatis. Tunggu proses *syncing* hingga selesai.
4. **Jalankan Aplikasi:**:
   - Hubungkan HP Android fisik (dengan Opsi Developer aktif) atau gunakan Android Emulator (AVD).
   - Tekan tombol **Run (Segitiga Hijau)** di pojok kanan atas Android Studio.

---

## 📌 Cara Mengunggah Project ke GitHub (Hosting manual via Git CLI)

Jika Anda ingin mengunggah seluruh kode sumber ini ke repositori personal GitHub Anda, ikuti langkah berikut lewat Terminal/CMD komputer lokal Anda:

1. Buat **Repository Baru** kosong di akun GitHub Anda (misal namanya: `monitoring-sampah-kendari`). **Jangan** centang opsi tambahkan README, .gitignore, atau lisensi saat pembuatan karena project ini sudah menyediakannya.
2. Buka Terminal / CMD Anda di dalam folder project ini:
   ```bash
   # Inisialisasi git lokal
   git init

   # Tambahkan semua file project
   git add .

   # Buat commit awal
   git commit -m "Initial commit: Dasbor Monitoring Sampah Kota Kendari"

   # Atur branch utama ke main
   git branch -M main

   # Hubungkan ke repositori GitHub Anda (Ganti url di bawah dengan milik Anda asli!)
   git remote add origin https://github.com/USERNAME_ANDA/monitoring-sampah-kendari.git

   # Push data ke GitHub
   git push -u origin main
   ```

---

## 🎨 Informasi Tambahan
- Folder `/app/src/main` berisi seluruh kode sumber utama aplikasi (`/java`) dan aset Visual/Tema (`/res`).
- File `package.json` yang ada di root ditambahkan hanya sebagai petunjuk interaktif jika suatu saat Anda sengaja menjalankan perintah berbasis Node/NPM. Proses build utama tetap menggunakan engine Gradle compiler bawaan Android.
- Aplikasi sepenuhnya terisolasi dan aman; kunci visual serta detail profil didesain reaktif demi kemudahan pengaturan.
