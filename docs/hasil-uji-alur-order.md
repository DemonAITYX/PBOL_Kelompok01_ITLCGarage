# Hasil Uji Alur Order Servis

Pengujian alur order servis pada aplikasi yang berjalan: membuat order, pemotongan stok, validasi, dan perubahan status.
Tanggal uji: 30 November 2026. Penguji: Yosua Valentino Gulo.

**Ringkasan:**

- Bagian A dan B (alur order dan status, UJ-01 sampai UJ-35): 35 skenario (42 pengecekan), seluruhnya **Lulus**.
- Bagian C (uji ulang dengan stok yang diubah lewat layar Sparepart, UJ-36 sampai UJ-51): dijalankan dua kali.
  Run 1 pada kode `main` menemukan **2 bug** (harga sparepart berlipat sepuluh saat diubah, dan tombol Restock tidak ada).
  Setelah keduanya diperbaiki, run 2 menghasilkan 18 pengecekan **Lulus**, 0 gagal.
- Uji otomatis lapisan service (`docs/pengujian.md` bagian 1): `SkenarioTest` 97 lulus, 0 gagal; `LaporanTest` 33 lulus, 0 gagal.
- Detail bug ada di bagian "Temuan bug".

## Lingkungan

| Komponen | Versi / keterangan |
|---|---|
| Java | OpenJDK Temurin 21.0.12 |
| Database | MySQL 8.0.30, instance lokal baru (port 3307, root tanpa password) |
| Driver | MySQL Connector/J 26.10.0 |
| Data awal | `database/schema.sql` lalu `database/seed.sql` (admin / admin123) |
| Aplikasi | `view.MainFrame`, kode branch `main` commit `bda9b82` (isi kode identik dengan `ef6275c` sebelum history `main` ditulis ulang). Bagian A dan B serta run 1 Bagian C memakai kode ini. Run 2 Bagian C memakai kode cabang `feature/uji-alur-order` setelah dua perbaikan (commit `db622c5` dan `5c4bfc0`). |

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

## Bagian C: uji ulang dengan stok yang diubah lewat layar Sparepart

Tujuan: memastikan order memakai stok hasil ubahan dari layar Data Master > Sparepart, dan order ditolak jelas saat stok habis.
Setiap run dimulai dari database yang di-reset (`schema.sql` lalu `seed.sql`: 0 order, Oli 20, Kampas 10, Busi 4).
Pengoperasian layar sama dengan Bagian A dan B. Kolom Run 1 adalah hasil pada kode `main` sebelum perbaikan,
kolom Run 2 adalah hasil setelah perbaikan bug B-01 dan B-02.

Urutan skenario: Busi dinaikkan dari 4 ke 10 lewat "Ubah" (UJ-38), dipakai order sampai habis (UJ-40 dan UJ-41),
order ditolak saat stok 0 (UJ-43 dan UJ-44), lalu stok diisi lagi lewat Restock (UJ-47) dan dipakai order lagi (UJ-50).

| No | Skenario | Langkah | Hasil yang diharapkan | Hasil aktual run 1 (sebelum perbaikan) | Hasil aktual run 2 (setelah perbaikan) | Status akhir |
|---|---|---|---|---|---|---|
| UJ-36 | Layar Sparepart memuat data seed | Buka Data Master > Sparepart | 3 baris; Busi stok 4 | Sama dengan harapan (3 baris, Busi Rp 25.000, stok 4) | Sama | Lulus |
| UJ-37 | Beranda sebelum stok diubah | Buka Beranda | Stok menipis 1, tabel berisi SP-003 Busi 4 | Sama | Sama | Lulus |
| UJ-38 | Ubah stok lewat layar tanpa menyentuh harga | Pilih baris Busi, ubah Stok 4 menjadi 10, klik Ubah | Tabel Busi Rp 25.000 dan stok 10; di database stok 10 dan harga 25000; tanpa dialog | Stok 10 benar, tetapi **harga tampil Rp 250.000** dan tersimpan 250000 di database (bug B-01) | Tabel "Rp 25.000 \| 10"; database stok 10, harga 25000; tanpa dialog | Lulus setelah perbaikan |
| UJ-39 | Beranda setelah stok naik | Buka Beranda | Stok menipis 0, tabel kosong | Stok menipis 0, tabel kosong | Sama | Lulus |
| UJ-40a | Pratinjau order dengan stok baru | Order Siti Rahma, Joko, keluhan "Ganti busi", jasa 20.000, Busi x6 (melebihi stok lama 4) | Total = 20.000 + 6 x 25.000 = Rp 170.000 | "Total: Rp 1.520.000" (akibat harga Busi rusak, B-01) | "Total: Rp 170.000" | Lulus setelah perbaikan |
| UJ-40b | Simpan order dengan stok baru | Klik Simpan Order | Dialog "Order #1 berhasil disimpan" Total Rp 170.000; database jasa 20000, total 170000, BARU; stok Busi 4 | Dialog dan database bertotal 1520000; stok Busi 4 | Dialog "Order #1 berhasil disimpan. Total: Rp 170.000"; database jasa 20000, total 170000, BARU; stok Busi 4 | Lulus setelah perbaikan |
| UJ-41 | Order yang menghabiskan stok | Order Budi Santoso, Andi, keluhan "Busi mati", jasa 0, Busi x4, simpan | Pratinjau Rp 100.000; Order #2 tersimpan; stok Busi 0 | Pratinjau dan order bertotal Rp 1.000.000 (B-01); stok Busi 0 | Pratinjau Rp 100.000; Order #2 tersimpan Rp 100.000; stok Busi 0 | Lulus setelah perbaikan |
| UJ-42 | Beranda setelah stok habis | Buka Beranda | Stok menipis 1; tabel memuat SP-003 Busi 0 | Sama | Sama | Lulus |
| UJ-43 | Order ditolak di layar saat stok habis | Order Servis: pilih Busi (stok 0), tambah x1 | Dialog "Stok Busi tidak cukup. Sisa stok: 0 ..."; keranjang kosong | Dialog "Stok Busi tidak cukup. Sisa stok: 0, sudah di daftar: 0."; 0 baris | Sama | Lulus |
| UJ-44 | Order ditolak oleh service saat stok habis **(service)** | `buatOrder` dengan Busi x1 saat stok 0 (melewati cek layar) | Ditolak dengan pesan stok tidak cukup; order tetap 2; stok Busi 0 | "Stok Busi tidak cukup. Sisa stok: 0, diminta: 1."; order 2; Busi 0 | Sama | Lulus |
| UJ-45 | Tombol Restock tersedia | Cari tombol Restock di layar Sparepart | Ada tombol Restock (dipakai di `docs/uji-gelombang-2.md` R02) | **Tidak ada.** Tombol yang ada: Cari, Tambah, Ubah, Hapus, Bersihkan (bug B-02) | Tombol Restock ada | Lulus setelah perbaikan |
| UJ-46a | Tombol Restock ada setelah perbaikan | Cari tombol Restock | Ada | Belum dijalankan di run 1 | Ada | Lulus |
| UJ-46b | Restock tanpa memilih baris | Klik Restock tanpa memilih baris | Dialog "Pilih sparepart yang akan di-restock." | Belum dijalankan di run 1 (tombol tidak ada) | Dialog sesuai | Lulus |
| UJ-47 | Restock menambah stok | Pilih Busi (stok 0), klik Restock, jumlah 10, OK | Dialog "Restock: Busi" dengan "Stok saat ini: 0"; tabel dan database Busi stok 10 | Belum dijalankan di run 1 (tombol tidak ada) | Dialog "Restock: Busi" memuat "Stok saat ini: 0"; tabel "Rp 25.000 \| 10"; database stok 10 | Lulus |
| UJ-48 | Restock dibatalkan | Pilih Busi, Restock jumlah 99, tekan Cancel | Stok Busi tetap 10 | Belum dijalankan di run 1 | Stok Busi tetap 10 | Lulus |
| UJ-49 | Beranda setelah restock | Buka Beranda | Stok menipis 0 | Belum dijalankan di run 1 | Stok menipis 0 | Lulus |
| UJ-50 | Order memakai stok hasil restock | Order Siti Rahma, Joko, keluhan "Ganti busi lagi", jasa 15.000, Busi x3 | Pratinjau Rp 90.000; Order #3 tersimpan; stok Busi 7 | Belum dijalankan di run 1 | Pratinjau Rp 90.000; dialog "Order #3 berhasil disimpan. Total: Rp 90.000"; stok Busi 7 | Lulus |
| UJ-51 | Stok akhir konsisten | Periksa stok setelah seluruh skenario Bagian C | Oli 20, Kampas 10, Busi 7; 3 order | Belum dijalankan di run 1 | Oli 20, Kampas 10, Busi 7; 3 order | Lulus |

Catatan Bagian C: pada run 1 pengecekan UJ-38 hanya memeriksa stok, sehingga program uji sempat menandainya lulus.
Harga yang salah baru terlihat dari nilai aktual tabel (Rp 250.000), lalu dikonfirmasi lewat database
(Busi harga 250000). Pengecekan harga ditambahkan sebelum run 2.

## Temuan bug

Dua bug ditemukan pada Bagian C. Keduanya ada di `SparepartPanel`, sudah diperbaiki, dan diperbaiki di commit terpisah.

### B-01 (tinggi): mengubah sparepart dari layar mengalikan harganya sepuluh

- **Gejala:** memilih satu baris di Data Master > Sparepart lalu menekan Ubah (walau hanya mengubah stok) membuat harga
  berlipat sepuluh: Busi Rp 25.000 menjadi Rp 250.000. Tidak ada dialog atau pesan kesalahan, sehingga tidak terlihat
  sampai harga di tabel diperhatikan. Total order berikutnya ikut salah (UJ-40a, UJ-40b, UJ-41 pada run 1).
- **Langkah mereproduksi:** pilih baris Busi, ubah Stok menjadi 10, klik Ubah, lihat kolom Harga.
- **Penyebab:** `SparepartPanel.isiForm` mengisi kolom harga dengan `String.valueOf(double)` sehingga menghasilkan
  `"25000.0"`. `FormatUtil.parseRupiah` membuang semua titik karena titik dianggap pemisah ribuan format Indonesia,
  jadi `"25000.0"` terbaca `250000`.
- **Perbaikan:** kolom harga diisi dengan `FormatUtil.formatRupiah` (`"Rp 25.000"`), yang memang dapat dibaca kembali
  oleh `parseRupiah`. Commit `db622c5`.
- **Dampak ke data:** sparepart apa pun yang pernah diubah lewat layar sebelum perbaikan ini mungkin sudah berharga
  sepuluh kali lipat. Perlu dicek di database masing-masing anggota tim, terutama setelah menjalankan langkah
  "ubah stok" dari `docs/uji-gelombang-2.md` (B04, B06, B08, R06).
- **Mengapa lolos uji otomatis:** `SparepartService.ubah` menerima `double` yang sudah jadi. Kesalahan terjadi di layar,
  di antara kolom teks dan service, sehingga tidak tersentuh `SkenarioTest`.

### B-02 (sedang): tombol Restock tidak ada di layar Sparepart

- **Gejala:** layar Sparepart hanya punya tombol Cari, Tambah, Ubah, Hapus, dan Bersihkan. Langkah R02 pada
  `docs/uji-gelombang-2.md` ("Pilih SP-001, klik Restock") tidak bisa dijalankan. Stok hanya bisa diubah lewat Ubah.
- **Penyebab:** method `SparepartPanel.restock()` dan dialognya sudah ada, tetapi tidak dipanggil dari tombol atau menu mana pun.
- **Perbaikan:** tambah tombol Restock di area atas layar (di samping Cari) yang memanggil `restock()`. Commit `5c4bfc0`.
  Perilakunya diuji pada UJ-46a sampai UJ-51.

## Catatan

- **Nomor order tidak selalu berurutan.** UJ-12 menyisipkan header order lalu membatalkannya. Nomor 3 ikut terpakai,
  sehingga order berikutnya bernomor #4. Ini perilaku normal InnoDB (nilai AUTO_INCREMENT tidak ikut di-rollback)
  dan tidak berdampak pada data. Pada run pertama, asumsi nomor #3 di program uji keliru; setelah diperbaiki,
  seluruh uji dijalankan ulang dari database yang di-reset dan hasil di atas berasal dari run ulang tersebut.
- **Validasi ganda stok.** Layar mengecek stok lebih dulu (UJ-09, UJ-10), lalu service mengecek ulang terhadap
  database (UJ-11), dan query potong stok memakai syarat `stok >= jumlah` (UJ-12). Ketiga lapis ini terbukti bekerja.
- **Yang belum diuji:** perubahan stok oleh dua pengguna yang menyimpan order pada saat bersamaan
  (balapan sungguhan di antara pengecekan dan pemotongan stok), penghapusan order (belum ada tombol atau menu
  hapus order di layar mana pun; hanya `OrderServisDAO.delete` yang ada), serta tampilan pada ukuran
  layar atau skala tampilan berbeda.
- **Bagian A dan B tidak diulang setelah perbaikan.** Dua perbaikan hanya menyentuh `SparepartPanel`, yang tidak
  dipakai oleh layar Order Servis maupun Laporan & Riwayat.
- **Yang belum diuji di Bagian C:** Restock dengan jumlah di luar rentang spinner (0 atau negatif), karena spinner
  membatasi minimum 1 sehingga tidak ada jalur input di layar.
- **Integrasi ke `main`.** Kedua perbaikan di atas juga masuk ke `main` lewat PR #13 dengan cara yang sedikit berbeda:
  kolom harga diisi `FormatUtil.formatInput` (angka polos, sehingga harga desimal tidak ikut terbulatkan) dan dialog
  Restock memakai `commitEdit` pada spinner. Saat PR ini digabung, `SparepartPanel` memakai versi `main`. Commit
  `db622c5` dan `5c4bfc0` tetap ada di riwayat sebagai catatan temuan dan perbaikan awal.
- **Data seed sudah bertambah.** Hasil di atas memakai seed lama (2 pelanggan, 2 mekanik, 3 sparepart). Seed sekarang
  memuat 7 pelanggan, 7 mekanik, dan 13 sparepart, sehingga angka seperti "Jumlah Pelanggan 2" akan menjadi 7.
- **Cara mengubah status sudah berganti.** Skenario UJ-24 sampai UJ-27 memakai menu klik kanan "Lanjutkan status".
  Setelah uji ini, perubahan status dilakukan lewat dropdown "Ubah status" di bawah tabel Riwayat, dengan dialog
  konfirmasi. Aturan statusnya tidak berubah, hanya cara memilihnya.
- **Kode `main` sudah berubah setelah uji ini.** PR #12 (role KASIR dan layar Kelola User) dan PR #13 (pemeriksaan
  kepemilikan kendaraan pada order, batas panjang input, penolakan nominal `NaN`) menyentuh alur order. Bagian A dan B
  belum dijalankan ulang di atas kode tersebut.
