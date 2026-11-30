-- Data awal ITLCGarage. Jalankan SETELAH schema.sql:
-- mysql -u root -p itlc_garage < database/seed.sql
--
-- Akun admin: username 'admin', password 'admin123'.
-- Akun kasir: username 'kasir', password 'kasir123'. Password disimpan sebagai hash SHA-256.
-- Id pelanggan, kendaraan, mekanik, dan sparepart dibuat tetap agar dokumen pengujian
-- selalu merujuk ke baris yang sama.

USE itlc_garage;

INSERT INTO users (username, password, nama_lengkap, role) VALUES
('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Administrator', 'ADMIN'),
('kasir', 'f02b7c1e519e4fa436147f7e1399974f9510aa9c8e0cb8be29151eb540f9d214', 'Kasir Bengkel', 'KASIR');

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
