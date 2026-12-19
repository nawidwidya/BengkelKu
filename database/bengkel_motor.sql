-- ============================================================
-- Sistem Informasi Bengkel Servis Motor
-- MySQL 8 (InnoDB) - DDL 5 tabel + data contoh
-- Jalankan seluruh script ini di MySQL Workbench / phpMyAdmin / mysql CLI.
-- ============================================================
DROP DATABASE IF EXISTS db_bengkel_motor;
CREATE DATABASE db_bengkel_motor CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE db_bengkel_motor;

-- ------------------------------------------------------------
-- 1. petugas (password disimpan sebagai hash SHA-256)
-- ------------------------------------------------------------
CREATE TABLE petugas (
    id_petugas INT AUTO_INCREMENT PRIMARY KEY,
    username   VARCHAR(30)  NOT NULL UNIQUE,
    password   CHAR(64)     NOT NULL,
    nama       VARCHAR(100) NOT NULL
) ENGINE = InnoDB;

-- ------------------------------------------------------------
-- 2. pelanggan (jenis: REGULER / MEMBER)
-- ------------------------------------------------------------
CREATE TABLE pelanggan (
    id_pelanggan INT AUTO_INCREMENT PRIMARY KEY,
    nama         VARCHAR(100) NOT NULL,
    no_hp        VARCHAR(15)  NOT NULL,
    jenis        ENUM('REGULER', 'MEMBER') NOT NULL,
    no_member    VARCHAR(20)  NULL UNIQUE
) ENGINE = InnoDB;

-- ------------------------------------------------------------
-- 3. item_servis (jenis: JASA / SPAREPART)
-- ------------------------------------------------------------
CREATE TABLE item_servis (
    id_item INT AUTO_INCREMENT PRIMARY KEY,
    kode    VARCHAR(10)  NOT NULL UNIQUE,
    nama    VARCHAR(100) NOT NULL,
    harga   BIGINT       NOT NULL CHECK (harga > 0),
    stok    INT          NOT NULL DEFAULT 0 CHECK (stok >= 0),
    jenis   ENUM('JASA', 'SPAREPART') NOT NULL
) ENGINE = InnoDB;

-- ------------------------------------------------------------
-- 4. servis (header transaksi)
-- ------------------------------------------------------------
CREATE TABLE servis (
    no_servis    VARCHAR(20) PRIMARY KEY,
    tanggal      DATE        NOT NULL,
    tgl_selesai  DATE        NULL,
    id_pelanggan INT         NOT NULL,
    id_petugas   INT         NOT NULL,
    no_polisi    VARCHAR(12) NOT NULL,
    keluhan      VARCHAR(200) NOT NULL DEFAULT '',
    status       ENUM('PROSES', 'SELESAI', 'BATAL') NOT NULL DEFAULT 'PROSES',
    diskon       BIGINT      NOT NULL DEFAULT 0,
    total_bayar  BIGINT      NOT NULL DEFAULT 0,
    CONSTRAINT fk_servis_pelanggan FOREIGN KEY (id_pelanggan) REFERENCES pelanggan (id_pelanggan),
    CONSTRAINT fk_servis_petugas   FOREIGN KEY (id_petugas)   REFERENCES petugas (id_petugas)
) ENGINE = InnoDB;

-- ------------------------------------------------------------
-- 5. detail_servis (baris item; bagian dari servis)
-- ------------------------------------------------------------
CREATE TABLE detail_servis (
    id_detail    INT AUTO_INCREMENT PRIMARY KEY,
    no_servis    VARCHAR(20) NOT NULL,
    id_item      INT         NOT NULL,
    jumlah       INT         NOT NULL CHECK (jumlah > 0),
    harga_satuan BIGINT      NOT NULL,
    subtotal     BIGINT      NOT NULL,
    CONSTRAINT fk_detail_servis FOREIGN KEY (no_servis) REFERENCES servis (no_servis) ON DELETE CASCADE,
    CONSTRAINT fk_detail_item   FOREIGN KEY (id_item)   REFERENCES item_servis (id_item)
) ENGINE = InnoDB;

-- ============================================================
-- DATA CONTOH
-- ============================================================

-- Login: username admin, password admin123 (juga kasir1 / kasir123)
INSERT INTO petugas (username, password, nama) VALUES
    ('admin',  SHA2('admin123', 256), 'Administrator Bengkel'),
    ('kasir1', SHA2('kasir123', 256), 'Kasir Satu');

-- Pelanggan: 3 reguler, 3 member (diskon 10%)
INSERT INTO pelanggan (nama, no_hp, jenis, no_member) VALUES
    ('Budi Santoso',  '081234567801', 'REGULER', NULL),
    ('Siti Aminah',   '081234567802', 'REGULER', NULL),
    ('Agus Prasetyo', '081234567803', 'REGULER', NULL),
    ('Dewi Lestari',  '081234567804', 'MEMBER',  'MBR-001'),
    ('Rudi Hartono',  '081234567805', 'MEMBER',  'MBR-002'),
    ('Maya Putri',    '081234567806', 'MEMBER',  'MBR-003');

-- Item servis. Jasa tidak memakai stok (stok 0).
-- Stok sparepart sudah mencerminkan transaksi contoh di bawah:
--   SP001 40 -1 = 39, SP002 25 -2 = 23, SP003 50 -4 = 46 (servis PROSES dan SELESAI memotong stok;
--   servis BATAL mengembalikan stok sehingga SP004 tetap 10).
INSERT INTO item_servis (kode, nama, harga, stok, jenis) VALUES
    ('JS001', 'Ganti Oli',          25000,  0, 'JASA'),
    ('JS002', 'Servis Rutin',       75000,  0, 'JASA'),
    ('JS003', 'Tune Up',           100000,  0, 'JASA'),
    ('JS004', 'Ganti Kampas Rem',   30000,  0, 'JASA'),
    ('SP001', 'Oli Mesin 1L',       55000, 39, 'SPAREPART'),
    ('SP002', 'Kampas Rem Depan',   45000, 23, 'SPAREPART'),
    ('SP003', 'Busi',               20000, 46, 'SPAREPART'),
    ('SP004', 'Rantai Motor',      120000, 10, 'SPAREPART'),
    ('SP005', 'Aki 12V',           250000,  8, 'SPAREPART');

-- Transaksi contoh (biaya sparepart = (harga + ongkos pasang 2.000) x jumlah)
-- 1) SELESAI, pelanggan reguler: 25.000 + 57.000 = 82.000, diskon 0
INSERT INTO servis (no_servis, tanggal, tgl_selesai, id_pelanggan, id_petugas, no_polisi, keluhan, status, diskon, total_bayar)
VALUES ('SRV-20261215-001', '2026-12-15', '2026-12-15', 1, 1, 'K 1234 AB', 'Ganti oli rutin', 'SELESAI', 0, 82000);
INSERT INTO detail_servis (no_servis, id_item, jumlah, harga_satuan, subtotal) VALUES
    ('SRV-20261215-001', 1, 1, 25000, 25000),
    ('SRV-20261215-001', 5, 1, 55000, 57000);

-- 2) SELESAI, member: 100.000 + 4 x 22.000 = 188.000, diskon 10% = 18.800, total 169.200
INSERT INTO servis (no_servis, tanggal, tgl_selesai, id_pelanggan, id_petugas, no_polisi, keluhan, status, diskon, total_bayar)
VALUES ('SRV-20261216-001', '2026-12-16', '2026-12-16', 4, 1, 'K 5678 CD', 'Mesin brebet, tune up', 'SELESAI', 18800, 169200);
INSERT INTO detail_servis (no_servis, id_item, jumlah, harga_satuan, subtotal) VALUES
    ('SRV-20261216-001', 3, 1, 100000, 100000),
    ('SRV-20261216-001', 7, 4, 20000, 88000);

-- 3) BATAL, reguler: stok sudah dikembalikan, diskon dan total 0
INSERT INTO servis (no_servis, tanggal, tgl_selesai, id_pelanggan, id_petugas, no_polisi, keluhan, status, diskon, total_bayar)
VALUES ('SRV-20261217-001', '2026-12-17', NULL, 2, 2, 'H 9012 EF', 'Rantai kendor (dibatalkan pelanggan)', 'BATAL', 0, 0);
INSERT INTO detail_servis (no_servis, id_item, jumlah, harga_satuan, subtotal) VALUES
    ('SRV-20261217-001', 2, 1, 75000, 75000),
    ('SRV-20261217-001', 8, 1, 120000, 122000);

-- 4) PROSES, member: 30.000 + 2 x 47.000 = 124.000, diskon 12.400, total 111.600
INSERT INTO servis (no_servis, tanggal, tgl_selesai, id_pelanggan, id_petugas, no_polisi, keluhan, status, diskon, total_bayar)
VALUES ('SRV-20261218-001', '2026-12-18', NULL, 5, 1, 'B 3456 GH', 'Rem blong', 'PROSES', 12400, 111600);
INSERT INTO detail_servis (no_servis, id_item, jumlah, harga_satuan, subtotal) VALUES
    ('SRV-20261218-001', 4, 1, 30000, 30000),
    ('SRV-20261218-001', 6, 2, 45000, 94000);
