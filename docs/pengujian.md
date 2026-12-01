# Pengujian Skenario Berhasil dan Gagal

Penguji: Bayu Pranoto. Cakupan: Login, Pelanggan, Kendaraan, Transaksi (Order Servis), dan stok menipis.

Ada dua bagian: **uji otomatis lapisan service** (sudah dijalankan) dan **uji manual lewat layar**
(daftar centang di bawah, dijalankan di komputer yang memiliki database).

## 1. Uji otomatis (lapisan service)

Berkas: `test/SkenarioTest.java` dan `test/FakeDao.java`. Tidak butuh database maupun JUnit.
`FakeDao` mengganti DAO dengan penyimpanan di memori lewat konstruktor service, sehingga yang diuji
murni aturan bisnis dan validasi di `service/`.

Jalankan dari folder utama proyek (Git Bash):

```
javac -encoding UTF-8 -d out $(find src test -name "*.java" | grep -v "src/view/")
java -cp out SkenarioTest
```

PowerShell:

```
$files = (Get-ChildItem -Recurse src,test -Filter *.java | Where-Object { $_.FullName -notmatch '\\view\\' }).FullName
javac -encoding UTF-8 -d out $files
java -cp out SkenarioTest
```

Hasil terakhir: **97 lulus, 0 gagal**.

| Modul | Kode | Yang diuji |
|---|---|---|
| Login | L01-L19 | Input kosong atau spasi, username/password salah (pesan sama), sesi tidak terbentuk saat gagal, login benar, logout, hanya ADMIN boleh menambah user, password minimal 6 karakter, role tidak valid, username kembar, password tersimpan sebagai hash |
| Pelanggan | P01-P21 | Nama wajib, no. HP 8-15 digit angka (boleh kosong), data null, nama/alamat dirapikan, cari tanpa peka huruf besar, ubah, id tidak ada, hapus yang masih dipakai (FK) |
| Kendaraan | K01-K19 | Pemilik, nomor polisi, merk wajib, rentang tahun 1980 sampai tahun ini, nomor polisi dinormalisasi huruf besar, nomor polisi kembar saat tambah dan ubah, ubah/hapus id tidak ada |
| Transaksi | T01-T31 | Pelanggan/kendaraan/mekanik/keluhan wajib, biaya jasa negatif, order tanpa jasa dan tanpa sparepart, jumlah 0 atau negatif, stok tidak cukup (termasuk setelah baris digabung), stok dan order tidak berubah saat gagal, total biaya, harga diambil dari master, alur status BARU -> PROSES -> SELESAI tanpa loncat atau mundur |
| Stok menipis | S01-S07 | Batas stok <= 5, restock mengurangi daftar menipis, restock 0, kurangi melebihi stok, kurangi sampai tepat 0 |

Temuan: tidak ada skenario yang menyimpang dari aturan di README pada lapisan service.

### Yang tidak tercakup uji otomatis

- **Atomisitas SQL** (order, detail, dan potong stok dalam satu transaksi, rollback saat gagal) ada di
  `OrderServisDAO` dan hanya bisa dibuktikan dengan database nyata. `FakeDao.Orders` hanya meniru perilakunya.
  Lihat uji manual M-T07.
- **Layar Swing** (dialog pesan kesalahan, tombol, tabel). Lihat daftar manual di bawah.
- Layar Sparepart dan Mekanik belum ada di `main` saat pengujian ini dibuat. Uji manual stok lewat layar
  Sparepart menunggu PR Vasha di-merge (Gelombang 2).

### Uji regresi bug

Berkas: `test/PerbaikanBugTest.java` (67 skenario, tanpa database). Menjaga agar bug berikut tidak kembali:
harga sparepart berlipat sepuluh saat diubah, `NaN`/`Infinity`/`5d` lolos sebagai nominal, pencarian
sparepart dan mekanik yang tidak berfungsi, input lebih panjang dari kolom database yang memunculkan
pesan menyesatkan, order dengan kendaraan milik pelanggan lain, sel CSV berawalan rumus,
pembulatan rupiah yang salah (1.500,5 tampil Rp 1.500) dan tampil "-Rp 0", status order yang bisa
mundur saat dua pengguna mengubah bersamaan, huruf besar-kecil yang bergantung locale (mis. Turki),
serta pesan login saat database tidak bisa dihubungi.

Dijalankan dengan cara yang sama seperti `SkenarioTest`, dengan nama kelas `PerbaikanBugTest`.
Hasil terakhir: **67 lulus, 0 gagal**.

Seluruh source sekarang hanya berisi karakter ASCII, jadi `javac` berhasil dengan encoding bawaan apa pun
(sebelumnya gagal di Windows dengan JDK lama karena karakter BOM mentah di `CsvExporter`).

## 2. Uji manual lewat layar

Belum dijalankan. Persiapan: database dibuat dari `schema.sql` dan `seed.sql`, `db.properties` terisi,
aplikasi dijalankan sesuai README. Isi kolom Hasil dengan LULUS/GAGAL dan catatan.

### Login

| No | Langkah | Hasil yang diharapkan | Hasil |
|---|---|---|---|
| M-L01 | Klik Masuk dengan kolom kosong | Dialog "Username dan password wajib diisi." | |
| M-L02 | admin / salah | "Username atau password salah." dan tetap di layar login | |
| M-L03 | hantu / admin123 | Pesan yang sama dengan M-L02 | |
| M-L04 | admin / admin123 | Masuk ke Beranda | |
| M-L05 | Tutup database lalu login | Pesan gagal akses database, aplikasi tidak crash | |

### Pelanggan

| No | Langkah | Hasil yang diharapkan | Hasil |
|---|---|---|---|
| M-P01 | Tambah dengan nama kosong | Ditolak, "Nama pelanggan wajib diisi." | |
| M-P02 | Tambah dengan no. HP "08abc" | Ditolak, pesan 8-15 digit | |
| M-P03 | Tambah nama dan no. HP valid | Muncul di tabel | |
| M-P04 | Cari sebagian nama dengan huruf kecil | Tabel tersaring | |
| M-P05 | Ubah data lalu simpan | Tabel menampilkan perubahan | |
| M-P06 | Hapus pelanggan yang punya kendaraan | Pesan gagal menghapus, data tetap ada | |
| M-P07 | Hapus pelanggan tanpa kendaraan | Hilang dari tabel | |

### Kendaraan

| No | Langkah | Hasil yang diharapkan | Hasil |
|---|---|---|---|
| M-K01 | Tambah tanpa memilih pemilik | Ditolak | |
| M-K02 | Tambah tanpa nomor polisi atau merk | Ditolak | |
| M-K03 | Tahun 1950 dan tahun depan | Ditolak, pesan rentang tahun | |
| M-K04 | Tambah "bk  123  ab" | Tersimpan sebagai "BK 123 AB" | |
| M-K05 | Tambah nomor polisi yang sama | Ditolak "sudah terdaftar" | |
| M-K06 | Hapus kendaraan yang sudah punya order | Pesan gagal menghapus | |

### Transaksi dan Riwayat

| No | Langkah | Hasil yang diharapkan | Hasil |
|---|---|---|---|
| M-T01 | Simpan tanpa memilih pelanggan, kendaraan, atau mekanik | Ditolak dengan pesan yang sesuai | |
| M-T02 | Keluhan kosong | Ditolak | |
| M-T03 | Biaya jasa 0 tanpa sparepart | Ditolak | |
| M-T04 | Jasa Rp50.000 saja | Tersimpan, total Rp50.000, status BARU, tampil di Riwayat | |
| M-T05 | Jasa + sparepart (cek total di form sama dengan di Riwayat) | Total = jasa + jumlah x harga | |
| M-T06 | Jumlah sparepart melebihi stok | Ditolak, stok di database tidak berubah | |
| M-T07 | Buat order dua sparepart, yang kedua dibuat gagal (mis. stok diubah lewat database di tengah proses) | Order tidak tersimpan, stok sparepart pertama tidak terpotong | |
| M-T08 | Order sukses lalu cek stok | Stok berkurang sesuai jumlah | |
| M-T09 | Riwayat: pilih order BARU, lihat dropdown "Ubah status" | Pilihannya BARU dan PROSES; tombol Simpan Status aktif | |
| M-T10 | Pilih PROSES lalu Simpan Status, jawab Ya | Status berubah di tabel dan database; ulangi untuk PROSES -> SELESAI | |
| M-T11 | Pilih PROSES lalu Simpan Status, jawab Tidak | Status tidak berubah | |
| M-T12 | Pilih order SELESAI | Dropdown dan tombol nonaktif, tertulis "sudah selesai" | |
| M-T13 | Tekan Simpan Status tanpa mengganti pilihan | Pesan agar memilih status berikutnya; status tidak berubah | |

### Beranda (stok menipis)

| No | Langkah | Hasil yang diharapkan | Hasil |
|---|---|---|---|
| M-B01 | Lihat daftar stok menipis di Beranda | Hanya sparepart dengan stok <= 5 | |
| M-B02 | Buat order yang menurunkan stok ke 5 atau kurang, kembali ke Beranda | Sparepart itu muncul di daftar | |
| M-B03 | Setelah layar Sparepart ada: restock di atas 5 | Hilang dari daftar menipis | |

### Sparepart dan Mekanik

| No | Langkah | Hasil yang diharapkan | Hasil |
|---|---|---|---|
| M-S01 | Pilih sparepart, tekan Ubah tanpa mengubah isi | Harga di tabel tetap sama (tidak berlipat sepuluh) | |
| M-S02 | Ketik sebagian kode atau nama di kolom cari Sparepart, tekan Cari atau Enter | Tabel hanya berisi yang cocok | |
| M-S03 | Pilih sparepart, tekan Restock, isi jumlah, OK | Stok bertambah sesuai jumlah | |
| M-S04 | Tekan Restock tanpa memilih baris | Muncul pesan untuk memilih sparepart | |
| M-S05 | Ketik sebagian nama di kolom cari Mekanik, tekan Cari atau Enter | Tabel hanya berisi yang cocok | |
| M-S06 | Cari pelanggan dengan kata kunci `_` atau `%` | Hanya nama yang benar-benar mengandung karakter itu | |

### Tampilan dan akun

| No | Langkah | Hasil yang diharapkan | Hasil |
|---|---|---|---|
| M-U01 | Perkecil jendela ke ukuran minimum, buka Laporan & Riwayat | Tombol Ekspor CSV dan Ekspor TXT tetap terlihat di bagian bawah | |
| M-U02 | Buka Laporan & Riwayat dengan beberapa order | Kolom Tanggal dan Pelanggan terbaca penuh, tidak berakhir "..." | |
| M-U03 | Buka Order Servis | Latar, tombol, dan tabel bertema sama dengan layar lain | |
| M-U04 | Login `kasir` / `kasir123` | Sidebar tanpa Sparepart, Mekanik, dan Kelola User | |
| M-U05 | Login `admin` / `admin123` | Semua menu tampil, termasuk Kelola User | |
| M-U06 | Matikan MySQL lalu coba login | Pesan menyebut MySQL dan db.properties | |
| M-U07 | Ekspor TXT dari Laporan & Riwayat lalu buka di editor teks | Kolom lurus, ada garis di bawah header, rupiah rata kanan, tanpa karakter tab | |
| M-U08 | Ekspor CSV lalu buka dengan klik ganda di Excel | Setiap kolom di selnya sendiri, baris sep tidak tampil, keluhan berisi titik koma tidak terpecah, dan kolom Tanggal berisi teks seperti 01/12/2026 08:37 (bukan  | |
