# ITLCGarage — Sistem Manajemen Bengkel Servis Motor

Aplikasi desktop Java Swing + JDBC (MySQL) untuk Tugas Besar PPBOL Kelompok 01.
Mencatat order servis motor, pemakaian sparepart, dan stok bengkel.

## Arsitektur

Kode dipisah per lapisan di folder `src/`:

| Paket | Tanggung jawab |
|---|---|
| `view/` | Tampilan Java Swing dan event. Tidak berisi SQL. |
| `service/` | Aturan bisnis dan validasi. Melempar `BusinessException` jika aturan dilanggar. |
| `dao/` | Query SQL/JDBC saja, melalui kontrak `CrudRepository<T>`. Tidak menampilkan dialog. |
| `model/` | Entity turunan `AbstractEntity`. |
| `exception/` | `BusinessException`. |
| `util/` | `DatabaseConnection`, `FormatUtil`, `CsvExporter`, dan utilitas lain. |

Alur satu permintaan: **view** -> **service** (validasi) -> **dao** (SQL) -> database.
Kesalahan dari DAO (`SQLException`) dibungkus service menjadi `BusinessException`
berpesan Indonesia, lalu view menampilkannya ke pengguna.

## Entitas dan Relasi

```mermaid
erDiagram
    USERS {
        int id PK
        string username UK
        string password
        string nama_lengkap
        string role
    }
    SPAREPART {
        int id PK
        string kode UK
        string nama
        double harga
        int stok
    }
    PELANGGAN {
        int id PK
        string nama
        string no_hp
        string alamat
    }
    KENDARAAN {
        int id PK
        int id_pelanggan FK
        string no_polisi UK
        string merk
        string tipe
        int tahun
    }
    MEKANIK {
        int id PK
        string nama
        string no_hp
        string spesialisasi
    }
    ORDER_SERVIS {
        int id PK
        int id_pelanggan FK
        int id_kendaraan FK
        int id_mekanik FK
        datetime tanggal
        string keluhan
        double biaya_jasa
        double total_biaya
        string status
    }
    DETAIL_SERVIS {
        int id PK
        int id_order FK
        int id_sparepart FK
        int jumlah
        double harga_satuan
    }
    PELANGGAN ||--o{ KENDARAAN : "memiliki"
    PELANGGAN ||--o{ ORDER_SERVIS : "membuat"
    KENDARAAN ||--o{ ORDER_SERVIS : "diservis"
    MEKANIK ||--o{ ORDER_SERVIS : "menangani"
    ORDER_SERVIS ||--o{ DETAIL_SERVIS : "memiliki"
    SPAREPART ||--o{ DETAIL_SERVIS : "dipakai pada"
```

## Aturan Bisnis

**Autentikasi**
- Username dan password wajib diisi. Pesan gagal login sengaja sama untuk username salah
  maupun password salah.
- Password disimpan sebagai hash SHA-256, tidak pernah sebagai teks asli.
- Hanya pengguna ber-role `ADMIN` yang boleh menambah, mengubah, dan menghapus pengguna. Password minimal 6 karakter.
  Role yang valid: `ADMIN` dan `KASIR`. Admin tidak boleh menghapus atau menurunkan role akunnya sendiri.
- Hak akses menu: `ADMIN` dapat membuka semua menu. `KASIR` tidak dapat membuka Sparepart, Mekanik, dan Kelola User;
  menu itu disembunyikan dan akses langsung ditolak.

**Pelanggan, Kendaraan, dan Mekanik**
- Nama pelanggan dan mekanik wajib diisi; kendaraan wajib punya pemilik, nomor polisi, dan merk.
  No. HP boleh kosong; jika diisi harus 8-15 digit angka.
- Nomor polisi unik, disimpan huruf besar dengan spasi tunggal. Tahun antara 1980 dan tahun berjalan (boleh kosong).
- Setiap kendaraan dimiliki satu pelanggan. Order hanya boleh memakai kendaraan milik pelanggan yang dipilih.
- Teks yang lebih panjang dari kolom database ditolak dengan pesan jelas (mis. keluhan maksimal 255 karakter).
- Data yang masih dipakai (pelanggan dengan kendaraan atau order, kendaraan atau mekanik pada order) tidak dapat dihapus.

**Sparepart**
- Kode unik dan wajib diisi, nama wajib diisi, harga dan stok tidak boleh negatif.
- Stok tidak boleh minus. Pengurangan stok ditolak jika stok tidak cukup.
- Stok dianggap menipis jika kurang dari atau sama dengan 5.

**Order Servis**
- Pelanggan, kendaraan, mekanik, dan keluhan wajib diisi.
- Order harus memiliki biaya jasa lebih dari 0 atau minimal satu sparepart.
- Jumlah tiap sparepart harus lebih dari 0. Baris dengan sparepart sama digabung.
- Harga satuan selalu diambil dari data sparepart saat transaksi dibuat, bukan dari input
  pengguna, lalu disimpan di `detail_servis` agar riwayat tidak berubah jika harga master berubah.
- **Total biaya = biaya jasa + jumlah (jumlah x harga satuan) seluruh sparepart.**
- Penyimpanan order, detail, dan pemotongan stok berjalan dalam **satu transaksi database**.
  Jika stok kurang atau ada langkah gagal, semuanya dibatalkan dan stok tidak berubah.
- Status diubah lewat dropdown "Ubah status" di bawah tabel pada layar Laporan & Riwayat (pilih order, pilih status
  berikutnya, Simpan Status, lalu konfirmasi).
- Status hanya boleh maju satu tahap: `BARU` -> `PROSES` -> `SELESAI`. Jika dua pengguna mengubah order yang sama
  bersamaan, perubahan yang kedua ditolak agar status tidak mundur.
- Menghapus order tidak mengembalikan stok.

**Laporan**
- Filter: tanggal awal, tanggal akhir (format `dd/MM/yyyy`, boleh kosong, kedua batas inklusif), dan status
  (`SEMUA`, `BARU`, `PROSES`, `SELESAI`). Tanggal awal tidak boleh setelah tanggal akhir.
- Omzet = jumlah `total_biaya` seluruh order yang lolos filter. Untuk omzet yang sudah pasti, pilih status `SELESAI`.
- Rekap per mekanik: jumlah order dan total pendapatan tiap mekanik, sesuai filter yang sama.
- Ekspor menulis tabel yang sedang tampil. `.csv` memakai pemisah `;` dan diawali baris petunjuk `sep=;` agar Excel memecah kolom apa pun pengaturan
  regionalnya (baris itu tidak tampil di Excel, tetapi tampil sebagai baris biasa di program lain seperti Google Sheets).
  Sel tanggal di CSV ditulis sebagai teks (`="01/12/2026 08:37"`) agar Excel tidak mengubahnya menjadi angka tanggal,
  yang bisa tampil `########` dan pada pengaturan regional Amerika dibaca dengan bulan dan hari tertukar. Lebar kolom
  tidak dapat diatur dari CSV; klik ganda garis tepi judul kolom di Excel untuk menyesuaikannya.
  `.txt` berupa tabel dengan kolom sejajar (teks rata kiri, angka dan rupiah rata kanan, ada garis di bawah header)
  yang rapi dibuka di editor teks mana pun. Keduanya ditulis UTF-8 dengan BOM.

## Konfigurasi Database

1. Salin `db.properties.example` menjadi `db.properties`, lalu sesuaikan URL, user, dan password.
2. Jalankan `database/schema.sql` lalu `database/seed.sql`:
   Git Bash, cmd, atau Linux/macOS: `mysql -u root -p < database/schema.sql` dan
   `mysql -u root -p itlc_garage < database/seed.sql`.
   PowerShell tidak mendukung operator `<`, jadi pakai: `mysql -u root -p -e "source database/schema.sql"` dan
   `mysql -u root -p itlc_garage -e "source database/seed.sql"`.
   **Peringatan:** `schema.sql` menjalankan `DROP DATABASE IF EXISTS itlc_garage`, sehingga seluruh data lama
   di database itu terhapus. Akun awal: `admin` / `admin123` (ADMIN) dan `kasir` / `kasir123` (KASIR).
3. Letakkan driver MySQL Connector/J di folder `lib/` (tidak ikut di repo).

`db.properties` berisi kredensial lokal dan sudah di-ignore oleh git.

## Menjalankan Aplikasi

Dari folder utama proyek (agar `db.properties` terbaca), setelah database siap:

PowerShell (Windows):

```
javac -encoding UTF-8 -d out -cp lib/mysql-connector-j-26.10.0.jar (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp "out;lib/mysql-connector-j-26.10.0.jar" view.MainFrame
```

Git Bash / Linux / macOS (pakai `:` pada classpath di Linux dan macOS):

```
javac -encoding UTF-8 -d out -cp lib/mysql-connector-j-26.10.0.jar $(find src -name "*.java")
java -cp "out:lib/mysql-connector-j-26.10.0.jar" view.MainFrame
```

Masuk dengan akun dari seed (`admin` atau `kasir`).
Menu tersedia di sidebar dan menu bar: Beranda, Pelanggan, Kendaraan, Order Servis, serta Laporan & Riwayat
(filter tanggal dan status, rekap per mekanik, ekspor CSV/TXT). Khusus ADMIN: Sparepart (termasuk restock),
Mekanik, dan Kelola User.

## Anggota Tim

| Nama | Peran |
|---|---|
| Nabil Akbar Soufyan | Project Manager + Backend |
| Muhammad Vasha Nadar | DB Engineer + Backend |
| Yosua Valentino Gulo | System Analyst + Backend |
| Albariqi Deanda Tarigan | Frontend + UI/UX |
| Bayu Pranoto | Frontend + QA |
