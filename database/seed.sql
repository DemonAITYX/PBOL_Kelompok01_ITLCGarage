-- Data awal ITLCGarage. Jalankan SETELAH schema.sql:
-- mysql -u root -p itlc_garage < database/seed.sql
--
-- Akun admin: username 'admin', password 'admin123' (hash SHA-256).
-- Id pelanggan, kendaraan, dan mekanik dibuat tetap (1 dan 2) agar cocok dengan
-- data sementara di layar Transaksi.

USE itlc_garage;

INSERT INTO users (username, password, nama_lengkap, role) VALUES
('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Administrator', 'ADMIN');

INSERT INTO mekanik (id, nama, no_hp, spesialisasi) VALUES
(1, 'Andi', '081111111111', 'Mesin'),
(2, 'Joko', '082222222222', 'Kelistrikan');

INSERT INTO pelanggan (id, nama, no_hp, alamat) VALUES
(1, 'Budi Santoso', '083333333333', 'Jl. Merdeka No. 1'),
(2, 'Siti Rahma', '084444444444', 'Jl. Sudirman No. 2');

INSERT INTO kendaraan (id, id_pelanggan, no_polisi, merk, tipe, tahun) VALUES
(1, 1, 'BK 1234 AB', 'Honda', 'Beat', 2020),
(2, 2, 'BK 5678 CD', 'Yamaha', 'NMAX', 2022);

INSERT INTO sparepart (id, kode, nama, harga, stok) VALUES
(1, 'SP-001', 'Oli Mesin 1L', 55000, 20),
(2, 'SP-002', 'Kampas Rem Depan', 85000, 10),
(3, 'SP-003', 'Busi', 25000, 4);
