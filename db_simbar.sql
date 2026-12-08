-- Dibantu AI: Skrip pembuatan basis data, tabel relasional, dan data awal SIMBAR.

CREATE DATABASE IF NOT EXISTS db_simbar
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE db_simbar;

CREATE TABLE IF NOT EXISTS paket_makanan (
    kode_paket VARCHAR(25) PRIMARY KEY,
    nama_paket VARCHAR(120) NOT NULL,
    menu_utama VARCHAR(255) NOT NULL,
    stok_porsi INT NOT NULL DEFAULT 0,
    harga_dasar DOUBLE NOT NULL DEFAULT 0,
    tipe_paket VARCHAR(20) NOT NULL,
    jenjang_pendidikan VARCHAR(100) NULL,
    bonus_susu TINYINT(1) NOT NULL DEFAULT 0,
    jenis_kebutuhan VARCHAR(100) NULL,
    biaya_kemasan_steril DOUBLE NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS sekolah_penerima (
    npsn VARCHAR(25) PRIMARY KEY,
    nama_sekolah VARCHAR(150) NOT NULL,
    alamat VARCHAR(255) NOT NULL,
    kuota_siswa INT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS transaksi_distribusi (
    id_transaksi VARCHAR(30) PRIMARY KEY,
    tanggal_kirim DATE NOT NULL,
    npsn VARCHAR(25) NOT NULL,
    kode_paket VARCHAR(25) NOT NULL,
    jumlah_porsi INT NOT NULL,
    total_anggaran DOUBLE NOT NULL,
    status_pengiriman VARCHAR(50) NOT NULL,
    CONSTRAINT fk_trx_sekolah
        FOREIGN KEY (npsn) REFERENCES sekolah_penerima(npsn)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_trx_paket
        FOREIGN KEY (kode_paket) REFERENCES paket_makanan(kode_paket)
        ON UPDATE CASCADE ON DELETE RESTRICT
);

INSERT IGNORE INTO paket_makanan (
    kode_paket, nama_paket, menu_utama, stok_porsi, harga_dasar,
    tipe_paket, jenjang_pendidikan, bonus_susu, jenis_kebutuhan, biaya_kemasan_steril
) VALUES
    ('PKT-01', 'Paket Sehat SD', 'Nasi, Ayam, Sayur', 180, 12000.0, 'REGULER', 'SD', 1, NULL, 0.0),
    ('PKT-02', 'Paket Bebas Alergi', 'Nasi, Daging, Sup', 50, 14000.0, 'KHUSUS', NULL, 0, 'Bebas Alergi', 2500.0);

INSERT IGNORE INTO sekolah_penerima (
    npsn, nama_sekolah, alamat, kuota_siswa
) VALUES
    ('10210001', 'SD Negeri 01 Medan', 'Jl. Sudirman No. 12', 180),
    ('10210002', 'SMP Negeri 03', 'Jl. Gatot Subroto', 300);