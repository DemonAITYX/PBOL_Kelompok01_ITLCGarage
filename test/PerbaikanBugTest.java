import dao.MekanikDAO;
import dao.SparepartDAO;
import exception.BusinessException;
import model.Kendaraan;
import model.Mekanik;
import model.Pelanggan;
import model.Sparepart;
import model.User;
import service.AuthService;
import service.KendaraanService;
import service.MekanikService;
import service.OrderServisService;
import service.PelangganService;
import service.SparepartService;
import util.CsvExporter;
import util.FormatUtil;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * Uji regresi untuk bug yang ditemukan saat pemeriksaan menyeluruh, tanpa database.
 * Jalankan seperti SkenarioTest (lihat docs/pengujian.md): java -cp out PerbaikanBugTest
 */
public class PerbaikanBugTest {

    private static int lulus;
    private static int gagal;

    public static void main(String[] args) throws Exception {
        ujiNominal();
        ujiPencarian();
        ujiPanjangInput();
        ujiAngkaTidakValid();
        ujiKepemilikanKendaraan();
        ujiCsvRumus();
        ujiFormatRupiah();
        ujiBalapanStatus();
        ujiAuthTambahan();
        ujiLocale();
        ujiPilihanStatus();
        System.out.println();
        System.out.println("Hasil: " + lulus + " lulus, " + gagal + " gagal");
        System.exit(gagal == 0 ? 0 : 1);
    }

    private static void ujiNominal() {
        System.out.println("== Nominal ==");
        cek("B01 harga 55000.0 diisikan ke form sebagai \"55000\"", "55000".equals(FormatUtil.formatInput(55000.0)));
        cek("B02 isi form lalu dibaca balik tidak berubah (bug harga x10)",
                ambil(() -> FormatUtil.parseRupiah(FormatUtil.formatInput(55000.0))) == 55000.0);
        cek("B03 harga desimal bulat-balik: 1500.5", ambil(() -> FormatUtil.parseRupiah(FormatUtil.formatInput(1500.5))) == 1500.5);
        cek("B04 format Rp tetap terbaca", ambil(() -> FormatUtil.parseRupiah("Rp 1.500.000")) == 1500000.0);
        cek("B05 koma desimal tetap terbaca", ambil(() -> FormatUtil.parseRupiah("1.500,50")) == 1500.5);
        cek("B06 angka negatif tetap terbaca agar ditolak service", ambil(() -> FormatUtil.parseRupiah("-5")) == -5.0);
        for (String t : new String[]{"NaN", "Infinity", "5d", "1e3", "abc", "1,2,3"}) {
            tolak("B07 nominal \"" + t + "\" ditolak", "bukan angka", () -> FormatUtil.parseRupiah(t));
        }
    }

    private static void ujiPencarian() {
        System.out.println("== Pencarian ==");
        SparepartDAO spDao = new SparepartDAO() {
            @Override
            public List<Sparepart> findAll() {
                List<Sparepart> l = new ArrayList<>();
                l.add(new Sparepart(1, "SP-001", "Oli Mesin", 55000, 20));
                l.add(new Sparepart(2, "SP-002", "Kampas Rem", 85000, 10));
                l.add(new Sparepart(3, "BS-003", "Busi", 25000, 4));
                return l;
            }
        };
        SparepartService sp = new SparepartService(spDao);
        cek("C01 cari sparepart berdasar nama", jumlah(() -> sp.cari("oli")) == 1);
        cek("C02 cari sparepart berdasar kode, tidak peka huruf besar", jumlah(() -> sp.cari("bs-")) == 1);
        cek("C03 cari sparepart kode bersama", jumlah(() -> sp.cari("SP-")) == 2);
        cek("C04 cari sparepart tidak ketemu", jumlah(() -> sp.cari("zzz")) == 0);
        cek("C05 kata kunci kosong mengembalikan semua", jumlah(() -> sp.cari("  ")) == 3);

        MekanikDAO mkDao = new MekanikDAO() {
            @Override
            public List<Mekanik> findAll() {
                List<Mekanik> l = new ArrayList<>();
                l.add(new Mekanik(1, "Andi", "081111111111", "Mesin"));
                l.add(new Mekanik(2, "Joko", "082222222222", "Kelistrikan"));
                return l;
            }
        };
        MekanikService mk = new MekanikService(mkDao);
        cek("C06 cari mekanik berdasar nama", jumlah(() -> mk.cari("and")) == 1);
        cek("C07 cari mekanik tidak ketemu", jumlah(() -> mk.cari("zzz")) == 0);
        cek("C08 kata kunci kosong mengembalikan semua mekanik", jumlah(() -> mk.cari("")) == 2);
    }

    private static void ujiPanjangInput() {
        System.out.println("== Panjang input ==");
        FakeDao.Pelanggans pDao = new FakeDao.Pelanggans();
        PelangganService ps = new PelangganService(pDao);
        berhasil("L01 nama pelanggan tepat 100 karakter diterima", () -> ps.tambah(new Pelanggan("a".repeat(100), "", "")));
        tolak("L02 nama pelanggan 101 karakter", "maksimal 100", () -> ps.tambah(new Pelanggan("a".repeat(101), "", "")));
        tolak("L03 alamat 256 karakter", "maksimal 255", () -> ps.tambah(new Pelanggan("Budi", "", "a".repeat(256))));
        tolak("L04 nama dengan spasi ujung dihitung setelah trim", "maksimal 100",
                () -> ps.tambah(new Pelanggan(" " + "a".repeat(101) + " ", "", "")));

        FakeDao.Kendaraans kDao = new FakeDao.Kendaraans();
        KendaraanService ks = new KendaraanService(kDao);
        tolak("L05 nomor polisi 16 karakter", "maksimal 15", () -> ks.tambah(new Kendaraan(1, "B".repeat(16), "Honda", "", 2020)));
        tolak("L06 merk 51 karakter", "maksimal 50", () -> ks.tambah(new Kendaraan(1, "B 1 A", "h".repeat(51), "", 2020)));
        tolak("L07 tipe 51 karakter", "maksimal 50", () -> ks.tambah(new Kendaraan(1, "B 1 A", "Honda", "t".repeat(51), 2020)));

        SparepartService sp = new SparepartService(new FakeDao.Spareparts());
        tolak("L08 kode sparepart 31 karakter", "maksimal 30", () -> sp.tambah(new Sparepart("k".repeat(31), "Oli", 1000, 1)));
        tolak("L09 nama sparepart 101 karakter", "maksimal 100", () -> sp.tambah(new Sparepart("K1", "n".repeat(101), 1000, 1)));

        MekanikService mk = new MekanikService(new MekanikDAO());
        tolak("L10 nama mekanik 101 karakter", "maksimal 100", () -> mk.tambah(new Mekanik("m".repeat(101), "", "")));
        tolak("L11 spesialisasi 101 karakter", "maksimal 100", () -> mk.tambah(new Mekanik("Andi", "", "s".repeat(101))));

        OrderServisService os = ordersService(1);
        tolak("L12 keluhan 256 karakter ditolak dengan pesan jelas", "Keluhan maksimal 255",
                () -> os.buatOrder(1, 1, 1, "k".repeat(256), 10000, null));
    }

    private static void ujiAngkaTidakValid() {
        System.out.println("== NaN dan tak hingga ==");
        OrderServisService os = ordersService(1);
        tolak("N01 biaya jasa NaN", "angka yang valid", () -> os.buatOrder(1, 1, 1, "Mogok", Double.NaN, null));
        tolak("N02 biaya jasa tak hingga", "angka yang valid",
                () -> os.buatOrder(1, 1, 1, "Mogok", Double.POSITIVE_INFINITY, null));
        tolak("N03 pratinjau total dengan NaN", "angka yang valid", () -> os.hitungTotal(Double.NaN, null));
        SparepartService sp = new SparepartService(new FakeDao.Spareparts());
        tolak("N04 harga sparepart NaN", "angka yang valid", () -> sp.tambah(new Sparepart("K1", "Oli", Double.NaN, 1)));
        tolak("N05 harga sparepart tak hingga", "angka yang valid",
                () -> sp.tambah(new Sparepart("K1", "Oli", Double.POSITIVE_INFINITY, 1)));
        tolak("N06 harga sparepart negatif tetap ditolak", "tidak boleh negatif", () -> sp.tambah(new Sparepart("K1", "Oli", -1, 1)));
    }

    private static void ujiKepemilikanKendaraan() {
        System.out.println("== Kepemilikan kendaraan pada order ==");
        OrderServisService os = ordersService(2);
        tolak("K01 kendaraan milik pelanggan lain ditolak", "bukan milik pelanggan",
                () -> os.buatOrder(1, 1, 1, "Mogok", 50000, null));
        berhasil("K02 kendaraan milik pelanggan yang sama diterima", () -> os.buatOrder(2, 1, 1, "Mogok", 50000, null));
        tolak("K03 kendaraan tidak ada", "tidak ditemukan", () -> os.buatOrder(2, 99, 1, "Mogok", 50000, null));
    }

    private static void ujiCsvRumus() throws Exception {
        System.out.println("== Ekspor CSV ==");
        File dir = Files.createTempDirectory("csvrumus").toFile();
        File csv = new File(dir, "a.csv");
        List<String[]> baris = new ArrayList<>();
        baris.add(new String[]{"=HYPERLINK(\"http://x\")", "+1", "-1", "@SUM(A1)", "Biasa", ""});
        CsvExporter.eksporKe(csv, new String[]{"a", "b", "c", "d", "e", "f"}, baris);
        String isi = new String(Files.readAllBytes(csv.toPath()), StandardCharsets.UTF_8);
        String[] garis = isi.split("\r\n");
        cek("E01 sel berawalan = diberi apostrof", garis[1].startsWith("\"'=HYPERLINK("));
        cek("E02 sel berawalan + - @ diberi apostrof", garis[1].contains(";'+1;'-1;'@SUM(A1);"));
        cek("E03 teks biasa tidak berubah", garis[1].endsWith(";Biasa;"));
        File txt = new File(dir, "a.txt");
        CsvExporter.eksporKe(txt, new String[]{"a"}, java.util.Collections.singletonList(new String[]{"=1+1"}));
        String isiTxt = new String(Files.readAllBytes(txt.toPath()), StandardCharsets.UTF_8);
        cek("E04 berkas txt tidak diubah", isiTxt.contains("\r\n=1+1\r\n"));
    }

    private static void ujiFormatRupiah() {
        System.out.println("== Format rupiah ==");
        cek("R01 1500,5 dibulatkan ke atas", "Rp 1.501".equals(FormatUtil.formatRupiah(1500.5)));
        cek("R02 2500,5 dibulatkan ke atas (bukan ke genap)", "Rp 2.501".equals(FormatUtil.formatRupiah(2500.5)));
        cek("R03 0,5 menjadi Rp 1", "Rp 1".equals(FormatUtil.formatRupiah(0.5)));
        cek("R04 -0,4 tidak tampil sebagai -Rp 0", "Rp 0".equals(FormatUtil.formatRupiah(-0.4)));
        cek("R05 negatif biasa tetap bertanda", "-Rp 1.234.567".equals(FormatUtil.formatRupiah(-1234567)));
        cek("R06 bilangan bulat tidak berubah", "Rp 55.000".equals(FormatUtil.formatRupiah(55000)));
    }

    private static void ujiBalapanStatus() {
        System.out.println("== Perubahan status bersamaan ==");
        FakeDao.Spareparts spDao = new FakeDao.Spareparts();
        FakeDao.Kendaraans kDao = new FakeDao.Kendaraans();
        kDao.insert(new Kendaraan(1, "BK 1 A", "Honda", "Beat", 2020));
        FakeDao.Orders normal = new FakeDao.Orders(spDao);
        OrderServisService os = new OrderServisService(normal, new SparepartService(spDao), new KendaraanService(kDao));
        int id = ambil(() -> os.buatOrder(1, 1, 1, "Mogok", 50000, null)).getId();
        berhasil("S01 ubah status normal BARU -> PROSES", () -> os.ubahStatus(id, "PROSES"));

        // Pengguna lain sudah mengubah status di antara pembacaan dan penulisan: update bersyarat gagal
        FakeDao.Orders berebut = new FakeDao.Orders(spDao) {
            @Override
            public boolean updateStatus(int idOrder, String statusLama, String statusBaru) {
                return false;
            }
        };
        OrderServisService os2 = new OrderServisService(berebut, new SparepartService(spDao), new KendaraanService(kDao));
        int id2 = ambil(() -> os2.buatOrder(1, 1, 1, "Rem", 50000, null)).getId();
        tolak("S02 status yang sudah diubah pengguna lain tidak ditimpa", "sudah diubah pengguna lain",
                () -> os2.ubahStatus(id2, "PROSES"));
        tolak("S03 lanjutkanStatus juga ditolak pada kondisi yang sama", "sudah diubah pengguna lain",
                () -> os2.lanjutkanStatus(id2));
    }

    private static void ujiAuthTambahan() {
        System.out.println("== Autentikasi tambahan ==");
        dao.UserDAO mati = new dao.UserDAO() {
            @Override
            public User findByUsername(String username) throws java.sql.SQLException {
                throw new java.sql.SQLException("Communications link failure");
            }
        };
        tolak("A01 database mati: pesan memberi petunjuk", "db.properties", () -> new AuthService(mati).login("admin", "admin123"));

        FakeDao.Users dao = new FakeDao.Users();
        dao.data.add(new User(1, "admin", AuthService.hash("admin123"), "Administrator", User.ROLE_ADMIN));
        AuthService auth = new AuthService(dao);
        berhasil("A02 login admin", () -> auth.login("admin", "admin123"));
        tolak("A03 username 51 karakter", "Username maksimal 50",
                () -> auth.register("u".repeat(51), "abcdef", "Nama", User.ROLE_KASIR));
        tolak("A04 nama lengkap 101 karakter", "Nama lengkap maksimal 100",
                () -> auth.register("baru", "abcdef", "n".repeat(101), User.ROLE_KASIR));
        berhasil("A05 username tepat 50 karakter diterima",
                () -> auth.register("u".repeat(50), "abcdef", "Nama", User.ROLE_KASIR));
        tolak("A06 ubah user dengan nama 101 karakter", "Nama lengkap maksimal 100",
                () -> auth.ubahUser(1, "n".repeat(101), User.ROLE_ADMIN, ""));
    }

    private static void ujiLocale() {
        System.out.println("== Locale ==");
        java.util.Locale semula = java.util.Locale.getDefault();
        try {
            java.util.Locale.setDefault(java.util.Locale.forLanguageTag("tr-TR"));
            FakeDao.Kendaraans kDao = new FakeDao.Kendaraans();
            KendaraanService ks = new KendaraanService(kDao);
            berhasil("O01 simpan nomor polisi bergaris i pada locale Turki",
                    () -> ks.tambah(new Kendaraan(1, "bk 12 ai", "Honda", "", 2020)));
            cek("O02 nomor polisi tetap A-I biasa, bukan huruf Turki",
                    kDao.data.size() == 1 && "BK 12 AI".equals(kDao.data.get(0).getNoPolisi()));
        } finally {
            java.util.Locale.setDefault(semula);
        }
    }

    private static void ujiPilihanStatus() {
        System.out.println("== Pilihan dropdown status ==");
        OrderServisService os = ordersService(1);
        cek("D01 BARU: pilihan BARU dan PROSES",
                java.util.Arrays.asList("BARU", "PROSES").equals(os.getStatusTersedia("BARU")));
        cek("D02 PROSES: pilihan PROSES dan SELESAI",
                java.util.Arrays.asList("PROSES", "SELESAI").equals(os.getStatusTersedia("PROSES")));
        cek("D03 SELESAI: hanya satu pilihan (tidak bisa mundur)",
                java.util.Arrays.asList("SELESAI").equals(os.getStatusTersedia("SELESAI")));
        int id = ambil(() -> os.buatOrder(1, 1, 1, "Mogok", 50000, null)).getId();
        tolak("D04 loncat BARU ke SELESAI tetap ditolak walau dipilih paksa", "tidak dapat diubah",
                () -> os.ubahStatus(id, "SELESAI"));
        berhasil("D05 pilihan dari dropdown (PROSES) diterima", () -> os.ubahStatus(id, os.getStatusTersedia("BARU").get(1)));
    }

    // ---------- bantu ----------

    /** Layanan order dengan satu kendaraan (id 1) milik pelanggan {@code idPemilik}. */
    private static OrderServisService ordersService(int idPemilik) {
        FakeDao.Spareparts spDao = new FakeDao.Spareparts();
        FakeDao.Kendaraans kDao = new FakeDao.Kendaraans();
        kDao.insert(new Kendaraan(idPemilik, "BK 1 A", "Honda", "Beat", 2020));
        return new OrderServisService(new FakeDao.Orders(spDao), new SparepartService(spDao), new KendaraanService(kDao));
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

    private static int jumlah(Ambil<? extends List<?>> a) {
        List<?> l = ambil(a);
        return l == null ? -1 : l.size();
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
