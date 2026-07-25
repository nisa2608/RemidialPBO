-- =========================================================
-- Database: db_klinik
-- Aplikasi: Sistem Klinik Sederhana (PBO - Java Swing + MySQL)
-- =========================================================

CREATE DATABASE IF NOT EXISTS db_klinik;
USE db_klinik;

-- Tabel 1: Pasien
CREATE TABLE IF NOT EXISTS pasien (
    id_pasien       VARCHAR(10) PRIMARY KEY,
    nama            VARCHAR(100) NOT NULL,
    jenis_kelamin   VARCHAR(15) NOT NULL,
    no_telepon      VARCHAR(15),
    tanggal_lahir   DATE NOT NULL,
    alamat          VARCHAR(200),
    golongan_darah  VARCHAR(3)
);

-- Tabel 2: Dokter
CREATE TABLE IF NOT EXISTS dokter (
    id_dokter       VARCHAR(10) PRIMARY KEY,
    nama            VARCHAR(100) NOT NULL,
    jenis_kelamin   VARCHAR(15) NOT NULL,
    no_telepon      VARCHAR(15),
    spesialisasi    VARCHAR(50),
    jadwal_praktik  VARCHAR(100)
);

-- Tabel 3: Obat
CREATE TABLE IF NOT EXISTS obat (
    kode_obat       VARCHAR(10) PRIMARY KEY,
    nama_obat       VARCHAR(100) NOT NULL,
    satuan          VARCHAR(20),
    harga_satuan    DECIMAL(10,2) NOT NULL DEFAULT 0,
    stok            INT NOT NULL DEFAULT 0
);

-- Tabel 4: Pendaftaran (transaksi kunjungan, relasi ke pasien & dokter)
CREATE TABLE IF NOT EXISTS pendaftaran (
    id_pendaftaran  VARCHAR(10) PRIMARY KEY,
    id_pasien       VARCHAR(10) NOT NULL,
    id_dokter       VARCHAR(10) NOT NULL,
    waktu_daftar    DATETIME NOT NULL,
    keluhan         VARCHAR(255),
    status          VARCHAR(20) NOT NULL DEFAULT 'Menunggu',
    CONSTRAINT fk_pendaftaran_pasien FOREIGN KEY (id_pasien) REFERENCES pasien(id_pasien)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_pendaftaran_dokter FOREIGN KEY (id_dokter) REFERENCES dokter(id_dokter)
        ON DELETE CASCADE ON UPDATE CASCADE
);

-- =========================================================
-- Data contoh (opsional, untuk mempermudah pengujian aplikasi)
-- =========================================================

INSERT INTO pasien (id_pasien, nama, jenis_kelamin, no_telepon, tanggal_lahir, alamat, golongan_darah) VALUES
('P001', 'Ahmad Fauzi', 'Laki-laki', '081234567890', '1998-05-17', 'Jl. Merdeka No. 10, Bandung', 'O'),
('P002', 'Siti Rahma', 'Perempuan', '081298765432', '2001-11-02', 'Jl. Sudirman No. 5, Bandung', 'A');

INSERT INTO dokter (id_dokter, nama, jenis_kelamin, no_telepon, spesialisasi, jadwal_praktik) VALUES
('D001', 'dr. Budi Santoso', 'Laki-laki', '081211112222', 'Umum', 'Senin-Jumat 08.00-14.00'),
('D002', 'dr. Nina Kartika', 'Perempuan', '081233334444', 'Anak', 'Selasa & Kamis 09.00-15.00');

INSERT INTO obat (kode_obat, nama_obat, satuan, harga_satuan, stok) VALUES
('O001', 'Paracetamol', 'Strip', 5000, 100),
('O002', 'Amoxicillin', 'Strip', 12000, 60),
('O003', 'Vitamin C', 'Botol', 25000, 40);

INSERT INTO pendaftaran (id_pendaftaran, id_pasien, id_dokter, waktu_daftar, keluhan, status) VALUES
('R001', 'P001', 'D001', '2026-07-24 09:00:00', 'Demam dan batuk', 'Selesai'),
('R002', 'P002', 'D002', '2026-07-25 10:30:00', 'Pemeriksaan rutin anak', 'Menunggu');
