# Uji Gelombang 2: Stok Menipis dan Perubahan Stok

Penguji: Bayu Pranoto. Tanggal: 2026-11-30.

**Prasyarat:**
- Database sudah dibuat dari `schema.sql` dan `seed.sql`
- `db.properties` terisi
- Aplikasi berjalan dari menu Beranda

**Catatan:** Stok menipis didefinisikan sebagai stok ≤ 5 (konstanta `SparepartService.BATAS_STOK_MENIPIS`).

---

## 1. Uji Stok Menipis di Beranda

### Persiapan

Dari `seed.sql`, data awal:
| Kode | Nama | Stok |
|---|---|---|
| SP-001 | Oli Mesin 1L | 20 |
| SP-002 | Kampas Rem Depan | 10 |
| SP-003 | Busi | 4 |

Selain tiga sparepart di atas, seed memuat SP-004 sampai SP-023 (total 23 sparepart). Semuanya berstok di atas 5,
sehingga hanya SP-003 (stok 4) yang menipis pada awalnya.

### Pengujian

| No | Langkah | Hasil yang diharapkan | Hasil |
|---|---|---|---|
| B01 | Buka Beranda | Kartu "Sparepart Stok Menipis" menunjukkan "1" | |
| B02 | Lihat tabel di bawah | Tabel berisi 1 baris: SP-003 (Busi, stok 4) | |
| B03 | Buka Data Master > Sparepart | Layar Sparepart terbuka, tabel berisi 23 sparepart (SP-001 sampai SP-023) | |
| B04 | Ubah SP-002 stok dari 10 menjadi 5 | Sparepart tersimpan | |
| B05 | Kembali ke Beranda | Kartu menunjukkan "2", tabel berisi SP-003 dan SP-002 | |
| B06 | Ubah SP-002 stok menjadi 6 | Sparepart tersimpan | |
| B07 | Kembali ke Beranda | Kartu kembali menunjukkan "1", tabel hanya berisi SP-003 | |
| B08 | Ubah SP-001 stok menjadi 0 | Sparepart tersimpan | |
| B09 | Kembali ke Beranda | Kartu menunjukkan "2", tabel berisi SP-001 dan SP-003 | |

---

## 2. Uji Perubahan Stok Lewat Transaksi

### Setup

Tambah sparepart baru (opsional) atau gunakan SP-001 (Oli Mesin, awalnya stok 20 atau lebih).

### Pengujian: Buat Order Kurangi Stok

| No | Langkah | Hasil yang diharapkan | Hasil |
|---|---|---|---|
| T01 | Catat stok SP-001 di Beranda (mis. 20) | Terlihat di tabel atau buka Sparepart untuk konfirmasi | |
| T02 | Buka Transaksi > Order Servis | Layar Transaksi terbuka | |
| T03 | Pilih pelanggan, kendaraan, mekanik | Pilihan berhasil | |
| T04 | Isi keluhan dan biaya jasa (mis. Rp 50.000) | Form terisi | |
| T05 | Tambah sparepart: SP-001 qty 5 | Baris muncul di keranjang, subtotal = 5 x 55.000 = 275.000 | |
| T06 | Total order = 50.000 + 275.000 = 325.000 | Tampil di form | |
| T07 | Simpan order | Dialog "Order Tersimpan", data hilang dari form | |
| T08 | Buka Sparepart > cari atau scroll SP-001 | SP-001 tampil dengan stok baru = 20 - 5 = 15 | |
| T09 | Buka Beranda | Jika stok SP-001 = 15 (> 5), tidak muncul di daftar menipis | |

### Pengujian: Restock

| No | Langkah | Hasil yang diharapkan | Hasil |
|---|---|---|---|
| R01 | Buka Sparepart | Daftar sparepart tampil, SP-001 stok 15 | |
| R02 | Pilih SP-001, klik Restock | Dialog "Restock: Oli Mesin 1L" terbuka, tampil stok saat ini = 15 | |
| R03 | Ubah jumlah restock menjadi 10 | Spinner berisi 10 | |
| R04 | Klik OK | Dialog tutup, Sparepart tabel dimuat ulang, SP-001 stok = 15 + 10 = 25 | |
| R05 | Buka Beranda | SP-001 tidak muncul di daftar menipis (stok 25 > 5) | |
| R06 | Kembali ke Sparepart, ubah SP-001 stok manual ke 3 | Sparepart tersimpan, SP-001 stok = 3 | |
| R07 | Buka Beranda | SP-001 kini muncul di daftar menipis (stok 3 ≤ 5) | |

---

## 3. Atomisitas Transaksi (Opsional, verifikasi lanjut)

**Tujuan:** Memastikan jika buat order gagal, stok tidak berubah.

| No | Langkah | Hasil yang diharapkan | Hasil |
|---|---|---|---|
| A01 | Buka Sparepart, catat stok SP-002 (10) | Terlihat stok 10 | |
| A02 | Ubah manual stok SP-002 jadi 2 di database* | - | |
| A03 | Buka Transaksi, coba buat order qty 5 SP-002 | Ditolak: "Stok SP-002 tidak cukup" | |
| A04 | Buka Sparepart | SP-002 tetap stok 2 (tidak diubah) | |

*Catatan: Langkah A02 perlu akses langsung database (mis. `UPDATE sparepart SET stok = 2 WHERE id = 2`). Jika tidak ingin repot, langkah ini bisa dilewati.

---

## Ringkasan

| Kategori | Lulus | Gagal | Catatan |
|---|---|---|---|
| **Beranda** | B01-B09 | | |
| **Transaksi & Stok** | T01-T09, R01-R07 | | |
| **Atomisitas** | A01-A04 | | Opsional |

**Kesimpulan:**
- [ ] Stok menipis di Beranda akurat
- [ ] Transaksi mengurangi stok
- [ ] Restock menambah stok
- [ ] Daftar menipis update otomatis
