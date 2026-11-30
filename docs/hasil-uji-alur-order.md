# Hasil Uji Alur Order Servis

Pengujian alur order servis pada aplikasi yang berjalan: membuat order, pemotongan stok, validasi, dan perubahan status.
Tanggal uji: 30 November 2026. Penguji: Yosua Valentino Gulo.

**Ringkasan:** 35 skenario (42 pengecekan), seluruhnya **Lulus**. Tidak ditemukan bug pada cakupan uji ini.

## Lingkungan

| Komponen | Versi / keterangan |
|---|---|
| Java | OpenJDK Temurin 21.0.12 |
| Database | MySQL 8.0.30, instance lokal baru (port 3307, root tanpa password) |
| Driver | MySQL Connector/J 26.10.0 |
| Data awal | `database/schema.sql` lalu `database/seed.sql` (admin / admin123) |
| Aplikasi | `view.MainFrame`, kode branch `main` commit `bda9b82` (isi kode identik dengan `ef6275c` sebelum history `main` ditulis ulang) |

Data awal yang dipakai: pelanggan Budi Santoso (BK 1234 AB, Honda Beat) dan Siti Rahma (BK 5678 CD, Yamaha NMAX),
mekanik Andi dan Joko, serta sparepart Oli Mesin 1L (stok 20, Rp 55.000), Kampas Rem Depan (stok 10, Rp 85.000),
dan Busi (stok 4, Rp 25.000). Kondisi ini sudah diperiksa sebelum uji dimulai: 0 order dan stok sesuai seed.

## Cara pengujian

Aplikasi dijalankan lewat `MainFrame.main` dengan database asli. Layar dioperasikan oleh program pengendali yang
mengisi field, memilih isi combo box, menekan tombol, dan mengirim event mouse (klik ganda dan klik kanan) ke
komponen Swing yang sebenarnya. Teks dialog yang muncul dibaca lalu ditutup otomatis. Hasil di database diperiksa
lewat koneksi JDBC terpisah, jadi tidak bergantung pada tampilan.

Batasan yang perlu diketahui:

- Pengoperasian bukan klik manual dengan mouse oleh manusia, tetapi lewat komponen Swing yang asli.
- Tiga hal tidak punya jalur di layar, sehingga diuji pada lapisan di bawahnya. Skenario terkait diberi keterangan
  **(service)** atau **(DAO)**: perubahan status loncat atau mundur, pelanggan atau mekanik belum dipilih,
  dan kegagalan di tengah transaksi database.
- Database yang dipakai adalah instance MySQL sementara, bukan MySQL utama di komputer penguji,
  karena `schema.sql` menjalankan `DROP DATABASE`.

## Hasil per skenario

| No | Skenario | Langkah | Hasil yang diharapkan | Hasil aktual | Status |
|---|---|---|---|---|---|
| UJ-01 | Login dengan password salah | Isi admin / salah, klik Masuk | Tetap di layar login, muncul pesan | Tetap di login, pesan "Username atau password salah." | Lulus |
| UJ-02 | Login benar | Isi admin / admin123, klik Masuk | Masuk ke layar utama | Sidebar dan Beranda tampil | Lulus |
| UJ-03 | Beranda sebelum ada order | Buka Beranda | Baru 0, Diproses 0, Selesai 0, Pendapatan Rp 0, Pelanggan 2, Stok menipis 1 (Busi) | Sama persis | Lulus |
| UJ-04 | Pratinjau total order | Order Servis: Budi Santoso, BK 1234 AB, Andi, keluhan "Ganti oli dan kampas rem", biaya jasa 50.000, tambah Oli x2 dan Kampas x1 | Total = 50.000 + (2 x 55.000) + (1 x 85.000) = Rp 245.000, 2 baris sparepart | "Total: Rp 245.000", 2 baris | Lulus |
| UJ-05 | Simpan order | Klik Simpan Order | Dialog "Order #1 berhasil disimpan", Total Rp 245.000; di database total 245000, jasa 50000, status BARU; form kosong kembali | Dialog sesuai; database: pelanggan 1, kendaraan 1, mekanik 1, jasa 50000, total 245000, BARU; form kembali ke Total Rp 0 dan 0 baris | Lulus |
| UJ-06 | Harga satuan diambil dari database | Periksa tabel `detail_servis` order #1 | Oli 2 @ 55000 dan Kampas 1 @ 85000 | Sama | Lulus |
| UJ-07 | Stok berkurang | Periksa stok setelah order #1 | Oli 18, Kampas 9, Busi tetap 4 | Oli 18, Kampas 9, Busi 4 | Lulus |
| UJ-08 | Sparepart sama dua kali digabung | Order Siti Rahma, Joko, keluhan "Busi mati", jasa 0, tambah Busi x1 lalu Busi x2, simpan | Pratinjau Rp 75.000 (2 baris di layar); order #2 tersimpan; database 1 baris detail Busi jumlah 3; total 75000; stok Busi 4 menjadi 1 | Pratinjau Rp 75.000 dengan 2 baris; dialog Order #2 Rp 75.000; database 1 baris "Busi 3 @ 25000"; jasa 0, total 75000, BARU; stok Busi 1 | Lulus |
| UJ-09 | Jumlah melebihi stok ditolak di layar | Dengan stok Busi 1, tambah Busi x2 | Dialog "Stok Busi tidak cukup. Sisa stok: 1", keranjang tetap kosong | Dialog sesuai, keranjang 0 baris | Lulus |
| UJ-10 | Akumulasi keranjang dihitung | Tambah Busi x1 dua kali (stok 1) | Penambahan pertama lolos, kedua ditolak "sudah di daftar: 1" | Pertama lolos (1 baris), kedua ditolak dengan pesan tersebut | Lulus |
| UJ-11 | Stok berubah dari luar, rollback | Buka layar Order Servis (stok Kampas tampak 9). Lewat SQL stok Kampas diubah menjadi 1. Isi Oli x1 dan Kampas x3 (Rp 320.000 di pratinjau), simpan | Ditolak "Stok Kampas Rem Depan tidak cukup. Sisa stok: 1, diminta: 3"; jumlah order tetap 2; stok Oli tetap 18 | Ditolak dengan pesan tersebut; order tetap 2; Oli 18, Kampas 1, Busi 1. Stok Kampas lalu dikembalikan ke 9 lewat SQL | Lulus |
| UJ-12 | Rollback transaksi database **(DAO)** | Panggil `OrderServisDAO.insert` dengan Oli x1 (cukup) lalu Kampas x100 (tidak cukup) | Gagal dengan SQLException; tidak ada order atau detail baru; stok Oli tidak berkurang | "Stok tidak cukup untuk sparepart id 2"; order tetap 2, detail tetap 3 baris; Oli 18, Kampas 9, Busi 1 | Lulus |
| UJ-13 | Tanpa biaya jasa dan tanpa sparepart | Keluhan "Cek umum", jasa 0, keranjang kosong, simpan | Ditolak "Order harus memiliki biaya jasa atau minimal satu sparepart."; order tetap 2 | Sesuai | Lulus |
| UJ-14 | Keluhan kosong | Keluhan dikosongkan, jasa 10.000, simpan | Ditolak "Keluhan wajib diisi." | Sesuai, order tetap 2 | Lulus |
| UJ-15 | Keluhan hanya spasi | Keluhan "   ", jasa 10.000, simpan | Ditolak "Keluhan wajib diisi." | Sesuai, order tetap 2 | Lulus |
| UJ-16 | Biaya jasa dikosongkan | Biaya jasa kosong, simpan | Ditolak "Nominal wajib diisi." | Sesuai, order tetap 2 | Lulus |
| UJ-17 | Biaya jasa berisi huruf | Biaya jasa "abc", simpan | Ditolak, pesan bahwa nominal bukan angka valid | "Nominal 'abc' bukan angka yang valid.", order tetap 2 | Lulus |
| UJ-18 | Biaya jasa negatif | Biaya jasa "-5000", simpan | Ditolak "Biaya jasa tidak boleh negatif." | Sesuai, order tetap 2 | Lulus |
| UJ-19 | Kendaraan kosong | Pilih pelanggan sementara yang tidak punya kendaraan (ditambah lewat SQL lalu dihapus), simpan | Combo kendaraan kosong; ditolak "Kendaraan wajib dipilih." | Combo 0 item; dialog sesuai; order tetap 2 | Lulus |
| UJ-20 | Pelanggan atau mekanik belum dipilih **(service)** | `buatOrder` dengan id pelanggan 0, lalu id mekanik 0 | "Pelanggan wajib dipilih." dan "Mekanik wajib dipilih."; order tetap 2 | Sesuai | Lulus |
| UJ-21 | Order muncul di Riwayat | Buka Laporan & Riwayat | 2 baris, terbaru di atas: #2 Siti Rahma, BK 5678 CD, Joko, Rp 0, Rp 75.000, BARU; #1 Budi Santoso, BK 1234 AB, Andi, Rp 50.000, Rp 245.000, BARU; omzet Rp 320.000 | Sama persis | Lulus |
| UJ-22 | Rincian order | Klik ganda baris #1 | Rincian memuat Oli x2 = Rp 110.000, Kampas x1 = Rp 85.000, Total Rp 245.000 | Sama | Lulus |
| UJ-23 | Beranda setelah 2 order BARU | Buka Beranda | Baru 2, Diproses 0, Selesai 0, Pendapatan Rp 0, Stok menipis 1 | Sama persis | Lulus |
| UJ-24 | Status BARU ke PROSES | Klik kanan #1, Lanjutkan status | Tanpa dialog; tabel dan database PROSES | Tanpa dialog; PROSES di keduanya | Lulus |
| UJ-25 | Status PROSES ke SELESAI | Klik kanan #1, Lanjutkan status | Tabel dan database SELESAI | SELESAI di keduanya | Lulus |
| UJ-26 | Memajukan order yang sudah SELESAI | Klik kanan #1, Lanjutkan status | Dialog "Order #1 sudah selesai."; status tetap SELESAI | Sesuai | Lulus |
| UJ-27 | Order #2 maju ke PROSES | Klik kanan #2, Lanjutkan status | PROSES di tabel dan database | Sesuai | Lulus |
| UJ-28 | Loncat BARU ke SELESAI **(service)** | Buat order baru lewat layar (menjadi #4, lihat catatan), lalu `ubahStatus(4, "SELESAI")` | Ditolak "Status tidak dapat diubah dari BARU ke SELESAI."; tetap BARU | Sesuai | Lulus |
| UJ-29 | Mundur PROSES ke BARU **(service)** | `ubahStatus(2, "BARU")` | Ditolak "...dari PROSES ke BARU."; tetap PROSES | Sesuai | Lulus |
| UJ-30 | Mundur SELESAI ke PROSES **(service)** | `ubahStatus(1, "PROSES")` | Ditolak "...dari SELESAI ke PROSES."; tetap SELESAI | Sesuai | Lulus |
| UJ-31 | Status yang sama **(service)** | `ubahStatus(2, "PROSES")` saat sudah PROSES | Ditolak "...dari PROSES ke PROSES." | Sesuai | Lulus |
| UJ-32 | Status tidak dikenal dan order tidak ada **(service)** | `ubahStatus(2, "BATAL")` dan `ubahStatus(999, "PROSES")` | "Status tidak valid." dan "Order servis tidak ditemukan." | Sesuai | Lulus |
| UJ-33 | Beranda dengan status campuran | #1 SELESAI (Rp 245.000), #2 PROSES (Rp 75.000), #4 BARU (Rp 20.000); buka Beranda | Baru 1, Diproses 1, Selesai 1, Pendapatan Rp 245.000 (hanya order SELESAI) | Baru 1, Diproses 1, Selesai 1, Pendapatan Rp 245.000, Stok menipis 1 | Lulus |
| UJ-34 | Filter Laporan status SELESAI | Pilih status SELESAI, klik Terapkan | 1 baris (#1), omzet Rp 245.000 | 1 baris (#1), "Omzet sesuai filter: Rp 245.000" | Lulus |
| UJ-35 | Stok akhir konsisten | Periksa stok setelah seluruh skenario | Oli 18, Kampas 9, Busi 1 (order #4 tanpa sparepart) | Oli 18, Kampas 9, Busi 1 | Lulus |

## Temuan bug

Tidak ada bug yang ditemukan pada cakupan uji di atas. Tidak ada perbaikan kode yang dilakukan.

## Catatan

- **Nomor order tidak selalu berurutan.** UJ-12 menyisipkan header order lalu membatalkannya. Nomor 3 ikut terpakai,
  sehingga order berikutnya bernomor #4. Ini perilaku normal InnoDB (nilai AUTO_INCREMENT tidak ikut di-rollback)
  dan tidak berdampak pada data. Pada run pertama, asumsi nomor #3 di program uji keliru; setelah diperbaiki,
  seluruh uji dijalankan ulang dari database yang di-reset dan hasil di atas berasal dari run ulang tersebut.
- **Validasi ganda stok.** Layar mengecek stok lebih dulu (UJ-09, UJ-10), lalu service mengecek ulang terhadap
  database (UJ-11), dan query potong stok memakai syarat `stok >= jumlah` (UJ-12). Ketiga lapis ini terbukti bekerja.
- **Yang belum diuji:** perubahan stok oleh dua pengguna yang menyimpan order pada saat bersamaan
  (balapan sungguhan di antara pengecekan dan pemotongan stok), penghapusan order, serta tampilan pada ukuran
  layar atau skala tampilan berbeda.
