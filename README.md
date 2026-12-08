# SIMBAR — Sistem Informasi Distribusi dan Stok Paket Makan Bergizi Gratis

## 1. Gambaran Umum Aplikasi
SIMBAR adalah aplikasi desktop Java Swing untuk mengelola data paket makanan bergizi, data sekolah penerima, stok porsi, serta pencatatan transaksi distribusi dengan penyimpanan data berbasis MySQL (JDBC/DAO).

## 2. Arsitektur & Struktur Paket
Proyek disusun menggunakan pemisahan lapisan agar mudah dipelihara dan diuji:
- `model`: Entitas domain (`PaketMakanan`, `PaketReguler`, `PaketKhusus`, `SekolahPenerima`, `TransaksiDistribusi`, interface `DapatDiekspor`, dan `PaketFactory`).
- `dao` & `controller`: Akses basis data (`KoneksiDatabase`, `SimbarDAO`) dan pengatur alur proses (`SimbarController`).
- `exception`: Eksepsi domain & validasi (`MbgException`, `DataTidakValidException`, `StokTidakCukupException`, `KuotaMelebihiBatasException`).
- `view` & `simbar_pbo2`: Antarmuka pengguna (`MainFrame`) dan titik masuk aplikasi (`SIMBAR_PBO2`).

## 3. Cara Menjalankan Aplikasi & Pengujian
1. Siapkan database MySQL (`db_simbar`) dan jalankan skrip SQL pembuatan tabel serta data awal.
2. Sesuaikan konfigurasi koneksi database (`KoneksiDatabase.java`) dengan kredensial MySQL lokal.
3. Buka proyek di Apache NetBeans IDE, pastikan *library* JDBC (dan *library* pengujian pada `Test Libraries`) terpasang, lalu jalankan kelas utama atau jalankan `SimbarTest` untuk pengujian unit.

## 4. Fitur Utama, Validasi, & Pengujian
- Pengelolaan data paket makanan (reguler & khusus dengan perhitungan biaya produksi polimorfik), sekolah penerima, serta transaksi distribusi.
- Validasi aturan bisnis dan eksepsi kustom (seperti pengecekan kecukupan stok dan batas kuota siswa).
- Pengujian unit pada `SimbarTest` mencakup skenario normal/polimorfisme, nilai batas stok/kuota, dan kondisi gagal/eksepsi.

## 5. Catatan Pengembangan & Atribusi AI
Pengembangan proyek ini dibantu AI untuk perancangan struktur pengujian unit (`SimbarTest`), penyusunan komentar dokumentasi/pola desain, serta pengecekan alur dan dokumentasi proyek. Seluruh kode akhir tetap diperiksa, disesuaikan dengan struktur kelas SIMBAR, dan diuji langsung di NetBeans.
