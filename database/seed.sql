-- Data awal ITLCGarage. Jalankan SETELAH schema.sql:
-- mysql -u root -p itlc_garage < database/seed.sql
--
-- Akun admin: username 'admin', password 'admin123'.
-- Akun kasir: username 'kasir', password 'kasir123'. Password disimpan sebagai hash SHA-256.
-- Id pelanggan, kendaraan, mekanik, dan sparepart dibuat tetap agar dokumen pengujian
-- selalu merujuk ke baris yang sama.
-- Sparepart yang berpasangan (depan dan belakang, kiri dan kanan) selalu ada kedua sisinya.
-- Hanya SP-003 (stok 4) yang menipis; sparepart SP-004 sampai SP-023 sengaja berstok di atas 5
-- agar skenario stok menipis di docs/uji-gelombang-2.md tetap berlaku.

USE itlc_garage;

INSERT INTO users (username, password, nama_lengkap, role) VALUES
('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Administrator', 'ADMIN'),
('kasir', 'f02b7c1e519e4fa436147f7e1399974f9510aa9c8e0cb8be29151eb540f9d214', 'Kasir Bengkel', 'KASIR');

INSERT INTO mekanik (id, nama, no_hp, spesialisasi) VALUES
(1, 'Andi', '081111111111', 'Mesin'),
(2, 'Joko', '082222222222', 'Kelistrikan'),
(3, 'Rudi Hartono', '085311110003', 'Rem dan Suspensi'),
(4, 'Fajar Nugroho', '085311110004', 'Servis Berkala'),
(5, 'Bambang Susilo', '085311110005', 'Transmisi dan Rantai'),
(6, 'Agus Salim', '085311110006', 'Kelistrikan dan Aki'),
(7, 'Dimas Saputra', '085311110007', 'Karburator dan Injeksi');

INSERT INTO pelanggan (id, nama, no_hp, alamat) VALUES
(1, 'Budi Santoso', '083333333333', 'Jl. Merdeka No. 1'),
(2, 'Siti Rahma', '084444444444', 'Jl. Sudirman No. 2'),
(3, 'Ahmad Fauzi', '085211110003', 'Jl. Gatot Subroto No. 12, Medan'),
(4, 'Dewi Lestari', '085211110004', 'Jl. Setia Budi No. 45, Medan'),
(5, 'Rizky Pratama', '085211110005', 'Jl. Sisingamangaraja No. 8, Medan'),
(6, 'Putri Ayu Handayani', '085211110006', 'Jl. Pancing No. 21, Medan'),
(7, 'Hendra Siregar', '085211110007', 'Jl. Karya Wisata No. 3, Medan');

INSERT INTO kendaraan (id, id_pelanggan, no_polisi, merk, tipe, tahun) VALUES
(1, 1, 'BK 1234 AB', 'Honda', 'Beat', 2020),
(2, 2, 'BK 5678 CD', 'Yamaha', 'NMAX', 2022);

INSERT INTO sparepart (id, kode, nama, harga, stok) VALUES
(1, 'SP-001', 'Oli Mesin 1L', 55000, 20),
(2, 'SP-002', 'Kampas Rem Depan', 85000, 10),
(3, 'SP-003', 'Busi', 25000, 4),
(4, 'SP-004', 'Filter Udara', 35000, 15),
(5, 'SP-005', 'Kampas Rem Belakang', 65000, 12),
(6, 'SP-006', 'Rantai Motor', 135000, 8),
(7, 'SP-007', 'Gear Set', 185000, 7),
(8, 'SP-008', 'Aki Motor 12V 5Ah', 275000, 9),
(9, 'SP-009', 'Ban Luar Belakang', 215000, 10),
(10, 'SP-010', 'Lampu Depan LED', 95000, 14),
(11, 'SP-011', 'Kabel Gas', 28000, 18),
(12, 'SP-012', 'Oli Gardan 80ml', 18000, 30),
(13, 'SP-013', 'Busi Iridium', 85000, 11),
(14, 'SP-014', 'Ban Luar Depan', 185000, 12),
(15, 'SP-015', 'Lampu Belakang LED', 75000, 10),
(16, 'SP-016', 'Ban Dalam Depan', 45000, 15),
(17, 'SP-017', 'Ban Dalam Belakang', 50000, 14),
(18, 'SP-018', 'Shockbreaker Depan', 350000, 8),
(19, 'SP-019', 'Shockbreaker Belakang', 325000, 8),
(20, 'SP-020', 'Spion Kiri', 40000, 20),
(21, 'SP-021', 'Spion Kanan', 40000, 20),
(22, 'SP-022', 'Lampu Sein Kiri', 30000, 16),
(23, 'SP-023', 'Lampu Sein Kanan', 30000, 16);
