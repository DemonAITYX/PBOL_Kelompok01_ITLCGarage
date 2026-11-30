import exception.BusinessException;
import model.DetailServis;
import model.Kendaraan;
import model.OrderServis;
import model.Pelanggan;
import model.Sparepart;
import model.User;
import service.AuthService;
import service.KendaraanService;
import service.OrderServisService;
import service.PelangganService;
import service.SparepartService;

import java.util.ArrayList;
import java.util.List;

/**
 * Pengujian skenario berhasil dan gagal untuk Login, Pelanggan, Kendaraan,
 * Transaksi (OrderServis), dan stok menipis, tanpa database dan tanpa framework uji.
 * Cara menjalankan ada di docs/pengujian.md. Keluar dengan kode 1 jika ada yang gagal.
 */
public class SkenarioTest {

    private static int lulus;
    private static int gagal;

    public static void main(String[] args) {
        ujiLogin();
        ujiPelanggan();
        ujiKendaraan();
        ujiTransaksi();
        ujiStokMenipis();
        System.out.println();
        System.out.println("Hasil: " + lulus + " lulus, " + gagal + " gagal");
        System.exit(gagal == 0 ? 0 : 1);
    }

    // ---------- Login ----------

    private static void ujiLogin() {
        System.out.println("== Login ==");
        FakeDao.Users dao = new FakeDao.Users();
        dao.data.add(new User(1, "admin", AuthService.hash("admin123"), "Administrator", User.ROLE_ADMIN));
        dao.data.add(new User(2, "kasir", AuthService.hash("kasir123"), "Kasir", User.ROLE_KASIR));
        AuthService auth = new AuthService(dao);

        tolak("L01 username kosong", "wajib diisi", () -> auth.login("", "admin123"));
        tolak("L02 password kosong", "wajib diisi", () -> auth.login("admin", ""));
        tolak("L03 username hanya spasi", "wajib diisi", () -> auth.login("   ", "admin123"));
        tolak("L04 username tidak ada", "Username atau password salah", () -> auth.login("hantu", "admin123"));
        tolak("L05 password salah", "Username atau password salah", () -> auth.login("admin", "salah"));
        cek("L06 gagal login tidak membuat sesi", !auth.isLoggedIn());
        berhasil("L07 login admin benar", () -> auth.login("admin", "admin123"));
        cek("L08 sesi aktif sebagai admin", auth.isLoggedIn() && auth.getCurrentUser().isAdmin());
        berhasil("L09 username diberi spasi tetap diterima", () -> auth.login("  admin ", "admin123"));
        auth.logout();
        cek("L10 logout menghapus sesi", !auth.isLoggedIn());
        tolak("L11 tambah user tanpa login", "Hanya admin",
                () -> auth.register("baru", "abcdef", "Baru", User.ROLE_KASIR));
        berhasil("L12 login kasir", () -> auth.login("kasir", "kasir123"));
        tolak("L13 kasir tidak boleh tambah user", "Hanya admin",
                () -> auth.register("baru", "abcdef", "Baru", User.ROLE_KASIR));
        berhasil("L14 login admin lagi", () -> auth.login("admin", "admin123"));
        tolak("L15 password kurang 6 karakter", "minimal 6",
                () -> auth.register("baru", "abc", "Baru", User.ROLE_KASIR));
        tolak("L16 role tidak valid", "Role tidak valid", () -> auth.register("baru", "abcdef", "Baru", "BOS"));
        tolak("L17 username sudah dipakai", "sudah dipakai",
                () -> auth.register("kasir", "abcdef", "Dobel", User.ROLE_KASIR));
        berhasil("L18 admin tambah user valid", () -> auth.register("baru", "abcdef", "Baru", User.ROLE_KASIR));
        cek("L19 password tersimpan sebagai hash",
                dao.findByUsername("baru").getPasswordHash().equals(AuthService.hash("abcdef")));
    }

    // ---------- Pelanggan ----------

    private static void ujiPelanggan() {
        System.out.println("== Pelanggan ==");
        FakeDao.Pelanggans dao = new FakeDao.Pelanggans();
        PelangganService svc = new PelangganService(dao);

        tolak("P01 nama kosong", "Nama pelanggan wajib", () -> svc.tambah(new Pelanggan("  ", "081234567890", "Medan")));
        tolak("P02 no HP berisi huruf", "angka 8-15", () -> svc.tambah(new Pelanggan("Budi", "08ab1234", "Medan")));
        tolak("P03 no HP terlalu pendek", "angka 8-15", () -> svc.tambah(new Pelanggan("Budi", "0812", "Medan")));
        tolak("P04 no HP terlalu panjang", "angka 8-15",
                () -> svc.tambah(new Pelanggan("Budi", "0812345678901234", "Medan")));
        tolak("P05 data null", "tidak boleh kosong", () -> svc.tambah(null));
        cek("P06 data ditolak tidak tersimpan", dao.data.isEmpty());
        Pelanggan budi = new Pelanggan("  Budi  ", "081234567890", " Medan ");
        berhasil("P07 tambah pelanggan valid", () -> svc.tambah(budi));
        cek("P08 nama dan alamat dirapikan", budi.getNama().equals("Budi") && budi.getAlamat().equals("Medan"));
        berhasil("P09 no HP kosong diperbolehkan", () -> svc.tambah(new Pelanggan("Sari", "", "")));
        cek("P10 id terisi setelah simpan", budi.getId() > 0);
        cek("P11 cari 'bud' (tidak peka huruf besar)", jumlahCari(svc, "bud") == 1);
        cek("P12 cari kosong mengembalikan semua", jumlahCari(svc, "") == 2);
        cek("P13 cari tidak ketemu", jumlahCari(svc, "zzz") == 0);
        budi.setNama("Budi Santoso");
        berhasil("P14 ubah pelanggan", () -> svc.ubah(budi));
        tolak("P15 ubah dengan nama kosong", "Nama pelanggan wajib",
                () -> svc.ubah(new Pelanggan(budi.getId(), "", "", "")));
        tolak("P16 ubah id tidak ada", "tidak ditemukan", () -> svc.ubah(new Pelanggan(999, "X", "", "")));
        tolak("P17 getById tidak ada", "tidak ditemukan", () -> svc.getById(999));
        tolak("P18 hapus id tidak ada", "tidak ditemukan", () -> svc.hapus(999));
        dao.gagalHapus = true;
        tolak("P19 hapus yang masih dipakai (FK)", "Gagal menghapus", () -> svc.hapus(budi.getId()));
        dao.gagalHapus = false;
        berhasil("P20 hapus pelanggan", () -> svc.hapus(budi.getId()));
        cek("P21 data berkurang setelah hapus", dao.data.size() == 1);
    }

    private static int jumlahCari(PelangganService svc, String kata) {
        try {
            return svc.cari(kata).size();
        } catch (BusinessException e) {
            return -1;
        }
    }

    // ---------- Kendaraan ----------

    private static void ujiKendaraan() {
        System.out.println("== Kendaraan ==");
        FakeDao.Kendaraans dao = new FakeDao.Kendaraans();
        KendaraanService svc = new KendaraanService(dao);
        int tahunDepan = java.time.Year.now().getValue() + 1;

        tolak("K01 pemilik belum dipilih", "Pemilik",
                () -> svc.tambah(new Kendaraan(0, "BK 1 A", "Honda", "Beat", 2020)));
        tolak("K02 nomor polisi kosong", "Nomor polisi wajib",
                () -> svc.tambah(new Kendaraan(1, " ", "Honda", "Beat", 2020)));
        tolak("K03 merk kosong", "Merk", () -> svc.tambah(new Kendaraan(1, "BK 1 A", "", "Beat", 2020)));
        tolak("K04 tahun sebelum 1980", "Tahun harus",
                () -> svc.tambah(new Kendaraan(1, "BK 1 A", "Honda", "Beat", 1979)));
        tolak("K05 tahun di masa depan", "Tahun harus",
                () -> svc.tambah(new Kendaraan(1, "BK 1 A", "Honda", "Beat", tahunDepan)));
        tolak("K06 data null", "tidak boleh kosong", () -> svc.tambah(null));
        cek("K07 data ditolak tidak tersimpan", dao.data.isEmpty());
        Kendaraan beat = new Kendaraan(1, "  bk  1234   abc ", "Honda", "Beat", 2020);
        berhasil("K08 tambah kendaraan valid", () -> svc.tambah(beat));
        cek("K09 nomor polisi dinormalisasi huruf besar", beat.getNoPolisi().equals("BK 1234 ABC"));
        tolak("K10 nomor polisi duplikat", "sudah terdaftar",
                () -> svc.tambah(new Kendaraan(1, "bk 1234 abc", "Yamaha", "Mio", 2019)));
        berhasil("K11 tahun 0 (kosong) diperbolehkan", () -> svc.tambah(new Kendaraan(1, "BK 9999 ZZ", "Yamaha", "Mio", 0)));
        Kendaraan mio = dao.data.get(1);
        mio.setNoPolisi("BK 1234 ABC");
        tolak("K12 ubah ke nomor polisi milik kendaraan lain", "sudah terdaftar", () -> svc.ubah(mio));
        mio.setNoPolisi("BK 8888 ZZ");
        berhasil("K13 ubah kendaraan valid", () -> svc.ubah(mio));
        berhasil("K14 ubah tanpa mengganti nomor polisi sendiri", () -> svc.ubah(beat));
        tolak("K15 ubah id tidak ada", "tidak ditemukan",
                () -> svc.ubah(new Kendaraan(999, 1, "A", "BK 5 X", "Honda", "Beat", 2020)));
        tolak("K16 getById tidak ada", "tidak ditemukan", () -> svc.getById(999));
        tolak("K17 hapus id tidak ada", "tidak ditemukan", () -> svc.hapus(999));
        berhasil("K18 hapus kendaraan", () -> svc.hapus(beat.getId()));
        cek("K19 data berkurang setelah hapus", dao.data.size() == 1);
    }

    // ---------- Transaksi ----------

    private static void ujiTransaksi() {
        System.out.println("== Transaksi (OrderServis) ==");
        FakeDao.Spareparts spDao = new FakeDao.Spareparts();
        Sparepart oli = spDao.tambah(1, "OLI-01", "Oli Mesin", 50000, 10);
        Sparepart kampas = spDao.tambah(2, "KMP-01", "Kampas Rem", 30000, 3);
        FakeDao.Orders orderDao = new FakeDao.Orders(spDao);
        FakeDao.Kendaraans kendDao = new FakeDao.Kendaraans();
        kendDao.insert(new Kendaraan(1, "BK 1 A", "Honda", "Beat", 2020));
        OrderServisService svc = new OrderServisService(orderDao, new SparepartService(spDao),
                new KendaraanService(kendDao));

        tolak("T01 pelanggan belum dipilih", "Pelanggan wajib", () -> svc.buatOrder(0, 1, 1, "Mogok", 50000, null));
        tolak("T02 kendaraan belum dipilih", "Kendaraan wajib", () -> svc.buatOrder(1, 0, 1, "Mogok", 50000, null));
        tolak("T03 mekanik belum dipilih", "Mekanik wajib", () -> svc.buatOrder(1, 1, 0, "Mogok", 50000, null));
        tolak("T04 keluhan kosong", "Keluhan wajib", () -> svc.buatOrder(1, 1, 1, "  ", 50000, null));
        tolak("T05 biaya jasa negatif", "tidak boleh negatif", () -> svc.buatOrder(1, 1, 1, "Mogok", -1, null));
        tolak("T06 tanpa jasa dan tanpa sparepart", "biaya jasa atau minimal satu sparepart",
                () -> svc.buatOrder(1, 1, 1, "Mogok", 0, new ArrayList<>()));
        tolak("T07 jumlah sparepart nol", "lebih dari 0",
                () -> svc.buatOrder(1, 1, 1, "Mogok", 0, daftar(minta(1, 0))));
        tolak("T08 jumlah sparepart negatif", "lebih dari 0",
                () -> svc.buatOrder(1, 1, 1, "Mogok", 0, daftar(minta(1, -2))));
        tolak("T09 sparepart tidak ada", "tidak ditemukan",
                () -> svc.buatOrder(1, 1, 1, "Mogok", 0, daftar(minta(99, 1))));
        tolak("T10 stok tidak cukup", "tidak cukup",
                () -> svc.buatOrder(1, 1, 1, "Ganti rem", 0, daftar(minta(2, 4))));
        cek("T11 gagal tidak mengubah stok dan tidak menyimpan order",
                kampas.getStok() == 3 && oli.getStok() == 10 && orderDao.data.isEmpty());
        tolak("T12 cukup per baris tapi kurang setelah digabung", "tidak cukup",
                () -> svc.buatOrder(1, 1, 1, "Ganti rem", 0, daftar(minta(2, 2), minta(2, 2))));
        cek("T13 stok tetap setelah gagal gabung", kampas.getStok() == 3);

        OrderServis jasaSaja = ambil(() -> svc.buatOrder(1, 1, 1, "Servis rutin", 75000, null));
        cek("T14 order hanya jasa: total = biaya jasa", jasaSaja != null && jasaSaja.getTotalBiaya() == 75000);
        cek("T15 status awal BARU", jasaSaja != null && OrderServis.STATUS_BARU.equals(jasaSaja.getStatus()));

        OrderServis campur = ambil(() -> svc.buatOrder(1, 1, 1, "Servis + oli", 25000,
                daftar(minta(1, 2), minta(2, 1), minta(1, 1))));
        cek("T16 total = jasa + sparepart (25000 + 3x50000 + 1x30000 = 205000)",
                campur != null && campur.getTotalBiaya() == 205000);
        cek("T17 baris sparepart sama digabung", campur != null && campur.getDetails().size() == 2);
        cek("T18 stok terpotong sesuai pemakaian", oli.getStok() == 7 && kampas.getStok() == 2);

        DetailServis curang = minta(1, 1);
        curang.setHargaSatuan(1);
        OrderServis harga = ambil(() -> svc.buatOrder(1, 1, 1, "Uji harga", 0, daftar(curang)));
        cek("T19 harga satuan diambil dari master, bukan input", harga != null && harga.getTotalBiaya() == 50000);
        oli.setHarga(99000);
        cek("T20 harga master berubah tidak mengubah order lama",
                harga != null && harga.getDetails().get(0).getHargaSatuan() == 50000);

        int id = jasaSaja.getId();
        tolak("T21 loncat status BARU -> SELESAI", "tidak dapat diubah",
                () -> svc.ubahStatus(id, OrderServis.STATUS_SELESAI));
        tolak("T22 status tidak valid", "Status tidak valid", () -> svc.ubahStatus(id, "BATAL"));
        tolak("T23 ubah status order tidak ada", "tidak ditemukan",
                () -> svc.ubahStatus(999, OrderServis.STATUS_PROSES));
        berhasil("T24 BARU -> PROSES", () -> svc.ubahStatus(id, OrderServis.STATUS_PROSES));
        tolak("T25 mundur PROSES -> BARU", "tidak dapat diubah", () -> svc.ubahStatus(id, OrderServis.STATUS_BARU));
        berhasil("T26 lanjutkanStatus PROSES -> SELESAI", () -> svc.lanjutkanStatus(id));
        tolak("T27 lanjutkan order yang sudah SELESAI", "sudah selesai", () -> svc.lanjutkanStatus(id));
        tolak("T28 filter status tidak valid", "Status tidak valid", () -> svc.getByStatus("XYZ"));
        cek("T29 filter SELESAI berisi 1 order", hitungStatus(svc, OrderServis.STATUS_SELESAI) == 1);

        tolak("T30 pratinjau total dengan jasa negatif", "tidak boleh negatif", () -> svc.hitungTotal(-5, null));
        cek("T31 pratinjau total 10000 + 2x50000 = 110000", pratinjauBenar(svc));
    }

    // ---------- Stok menipis (Beranda) ----------

    private static void ujiStokMenipis() {
        System.out.println("== Stok menipis ==");
        FakeDao.Spareparts spDao = new FakeDao.Spareparts();
        spDao.tambah(1, "A", "Banyak", 1000, 6);
        spDao.tambah(2, "B", "Batas", 1000, 5);
        spDao.tambah(3, "C", "Sedikit", 1000, 1);
        spDao.tambah(4, "D", "Habis", 1000, 0);
        SparepartService svc = new SparepartService(spDao);
        cek("S01 stok 5 ke bawah dianggap menipis (3 dari 4)", jumlahMenipis(svc) == 3);
        berhasil("S02 restock 'Batas' +10", () -> svc.tambahStok(2, 10));
        cek("S03 setelah restock, daftar menipis berkurang", jumlahMenipis(svc) == 2);
        tolak("S04 restock 0", "lebih dari 0", () -> svc.tambahStok(2, 0));
        tolak("S05 kurangi melebihi stok", "tidak cukup", () -> svc.kurangiStok(3, 2));
        tolak("S06 kurangi sparepart tidak ada", "tidak ditemukan", () -> svc.kurangiStok(99, 1));
        berhasil("S07 kurangi sampai tepat 0", () -> svc.kurangiStok(3, 1));
    }

    // ---------- Pembantu ----------

    private static int jumlahMenipis(SparepartService svc) {
        try {
            return svc.getStokMenipis().size();
        } catch (BusinessException e) {
            return -1;
        }
    }

    private static boolean pratinjauBenar(OrderServisService svc) {
        try {
            List<DetailServis> d = daftar(new DetailServis(1, "Oli", 2, 50000));
            return svc.hitungTotal(10000, d) == 110000;
        } catch (BusinessException e) {
            return false;
        }
    }

    private static int hitungStatus(OrderServisService svc, String status) {
        try {
            return svc.getByStatus(status).size();
        } catch (BusinessException e) {
            return -1;
        }
    }

    private static DetailServis minta(int idSparepart, int jumlah) {
        return new DetailServis(idSparepart, "", jumlah, 0);
    }

    private static List<DetailServis> daftar(DetailServis... d) {
        List<DetailServis> l = new ArrayList<>();
        for (DetailServis x : d) {
            l.add(x);
        }
        return l;
    }

    @FunctionalInterface
    private interface Aksi {
        void jalankan() throws Exception;
    }

    @FunctionalInterface
    private interface Ambil<T> {
        T jalankan() throws Exception;
    }

    private static <T> T ambil(Ambil<T> a) {
        try {
            return a.jalankan();
        } catch (Exception e) {
            System.out.println("  [!] pengecualian tak terduga: " + e);
            return null;
        }
    }

    private static void berhasil(String nama, Aksi aksi) {
        try {
            aksi.jalankan();
            cek(nama, true);
        } catch (Exception e) {
            cek(nama + " (pengecualian: " + e.getMessage() + ")", false);
        }
    }

    private static void tolak(String nama, String potonganPesan, Aksi aksi) {
        try {
            aksi.jalankan();
            cek(nama + " (seharusnya ditolak)", false);
        } catch (BusinessException e) {
            boolean cocok = e.getMessage() != null && e.getMessage().contains(potonganPesan);
            cek(nama + " -> \"" + e.getMessage() + "\"", cocok);
        } catch (Exception e) {
            cek(nama + " (jenis pengecualian salah: " + e + ")", false);
        }
    }

    private static void cek(String nama, boolean kondisi) {
        if (kondisi) {
            lulus++;
            System.out.println("  [LULUS] " + nama);
        } else {
            gagal++;
            System.out.println("  [GAGAL] " + nama);
        }
    }
}
