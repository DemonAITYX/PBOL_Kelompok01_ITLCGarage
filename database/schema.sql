-- Skema database ITLCGarage (MySQL 8+)
-- Jalankan: mysql -u root -p < database/schema.sql
-- Skrip ini membuat ulang database dari nol. Semua data lama akan terhapus.

DROP DATABASE IF EXISTS itlc_garage;
CREATE DATABASE itlc_garage CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE itlc_garage;

CREATE TABLE users (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password      VARCHAR(255) NOT NULL,            -- hash SHA-256 heksadesimal
    nama_lengkap  VARCHAR(100) NOT NULL,
    role          VARCHAR(10)  NOT NULL CHECK (role IN ('ADMIN', 'KASIR'))
) ENGINE = InnoDB;

CREATE TABLE sparepart (
    id     INT AUTO_INCREMENT PRIMARY KEY,
    kode   VARCHAR(30)  NOT NULL UNIQUE,
    nama   VARCHAR(100) NOT NULL,
    harga  DOUBLE       NOT NULL CHECK (harga >= 0),
    stok   INT          NOT NULL CHECK (stok >= 0)
) ENGINE = InnoDB;

CREATE TABLE mekanik (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    nama          VARCHAR(100) NOT NULL,
    no_hp         VARCHAR(20),
    spesialisasi  VARCHAR(100)
) ENGINE = InnoDB;

CREATE TABLE pelanggan (
    id     INT AUTO_INCREMENT PRIMARY KEY,
    nama   VARCHAR(100) NOT NULL,
    no_hp  VARCHAR(20),
    alamat VARCHAR(255)
) ENGINE = InnoDB;

CREATE TABLE kendaraan (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    id_pelanggan INT          NOT NULL,
    no_polisi    VARCHAR(15)  NOT NULL UNIQUE,
    merk         VARCHAR(50)  NOT NULL,
    tipe         VARCHAR(50),
    tahun        INT,
    CONSTRAINT fk_kendaraan_pelanggan FOREIGN KEY (id_pelanggan) REFERENCES pelanggan (id)
) ENGINE = InnoDB;

CREATE TABLE order_servis (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    id_pelanggan INT          NOT NULL,
    id_kendaraan INT          NOT NULL,
    id_mekanik   INT          NOT NULL,
    tanggal      DATETIME     NOT NULL,
    keluhan      VARCHAR(255) NOT NULL,
    biaya_jasa   DOUBLE       NOT NULL DEFAULT 0 CHECK (biaya_jasa >= 0),
    total_biaya  DOUBLE       NOT NULL DEFAULT 0 CHECK (total_biaya >= 0),
    status       VARCHAR(10)  NOT NULL CHECK (status IN ('BARU', 'PROSES', 'SELESAI')),
    CONSTRAINT fk_order_pelanggan FOREIGN KEY (id_pelanggan) REFERENCES pelanggan (id),
    CONSTRAINT fk_order_kendaraan FOREIGN KEY (id_kendaraan) REFERENCES kendaraan (id),
    CONSTRAINT fk_order_mekanik   FOREIGN KEY (id_mekanik)   REFERENCES mekanik (id)
) ENGINE = InnoDB;

CREATE TABLE detail_servis (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    id_order      INT    NOT NULL,
    id_sparepart  INT    NOT NULL,
    jumlah        INT    NOT NULL CHECK (jumlah > 0),
    harga_satuan  DOUBLE NOT NULL CHECK (harga_satuan >= 0),
    CONSTRAINT fk_detail_order     FOREIGN KEY (id_order)     REFERENCES order_servis (id),
    CONSTRAINT fk_detail_sparepart FOREIGN KEY (id_sparepart) REFERENCES sparepart (id)
) ENGINE = InnoDB;
