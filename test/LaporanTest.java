import dao.LaporanDAO;
import exception.BusinessException;
import model.LaporanOrder;
import model.RekapMekanik;
import service.LaporanService;
import util.CsvExporter;
import util.FormatUtil;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LaporanTest {

    private static int lulus;
    private static int gagal;

    static class FakeLaporanDao extends LaporanDAO {
        LocalDate dariTerakhir;
        LocalDate sampaiTerakhir;
        String statusTerakhir = "BELUM DIPANGGIL";
        final List<LaporanOrder> orders = new ArrayList<>();

        @Override
        public List<LaporanOrder> cariOrder(LocalDate dari, LocalDate sampai, String status) {
            dariTerakhir = dari;
            sampaiTerakhir = sampai;
            statusTerakhir = status;
            return new ArrayList<>(orders);
        }

        @Override
        public List<RekapMekanik> rekapPerMekanik(LocalDate dari, LocalDate sampai, String status) {
            statusTerakhir = status;
            return new ArrayList<>();
        }
    }

    public static void main(String[] args) throws Exception {
        ujiService();
        ujiParseTanggal();
        ujiCsv();
        System.out.println();
        System.out.println("Hasil: " + lulus + " lulus, " + gagal + " gagal");
        System.exit(gagal == 0 ? 0 : 1);
    }

    private static void ujiService() throws Exception {
        System.out.println("== LaporanService ==");
        FakeLaporanDao dao = new FakeLaporanDao();
        LaporanService svc = new LaporanService(dao);
        LocalDateTime t = LocalDateTime.of(2026, 5, 10, 9, 0);
        dao.orders.add(new LaporanOrder(1, t, "Budi", "BK 1 A", "Andi", "Rem", 50000, 135000, "SELESAI"));
        dao.orders.add(new LaporanOrder(2, t, "Siti", "BK 2 B", "Joko", "Busi", 20000, 45000, "BARU"));

        tolak("R01 tanggal awal setelah tanggal akhir", "Tanggal awal",
                () -> svc.getRiwayat(LocalDate.of(2026, 6, 2), LocalDate.of(2026, 6, 1), null));
        tolak("R02 status tidak valid", "Status tidak valid", () -> svc.getRiwayat(null, null, "BATAL"));
        tolak("R03 status tidak valid pada rekap", "Status tidak valid",
                () -> svc.getRekapPerMekanik(null, null, "XYZ"));
        svc.getRiwayat(null, null, "SEMUA");
        cek("R04 SEMUA diteruskan sebagai tanpa filter status", dao.statusTerakhir == null);
        svc.getRiwayat(null, null, "");
        cek("R05 status kosong = tanpa filter", dao.statusTerakhir == null);
        svc.getRiwayat(null, null, " selesai ");
        cek("R06 status dirapikan jadi huruf besar", "SELESAI".equals(dao.statusTerakhir));
        svc.getRiwayat(LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 1), null);
        cek("R07 rentang satu hari (dari = sampai) diperbolehkan",
                LocalDate.of(2026, 5, 1).equals(dao.dariTerakhir) && LocalDate.of(2026, 5, 1).equals(dao.sampaiTerakhir));
        svc.getRiwayat(null, LocalDate.of(2026, 5, 1), null);
        cek("R08 hanya batas akhir diperbolehkan", dao.dariTerakhir == null);
        cek("R09 omzet = jumlah total biaya (135000 + 45000)", svc.hitungOmzet(dao.orders) == 180000);
        cek("R10 omzet daftar kosong = 0", svc.hitungOmzet(new ArrayList<>()) == 0);
        cek("R11 omzet null = 0", svc.hitungOmzet(null) == 0);
    }

    private static void ujiParseTanggal() throws Exception {
        System.out.println("== FormatUtil.parseTanggal ==");
        cek("D01 tanggal valid", LocalDate.of(2026, 5, 10).equals(FormatUtil.parseTanggal("10/05/2026")));
        cek("D02 spasi di tepi diabaikan", LocalDate.of(2026, 5, 10).equals(FormatUtil.parseTanggal(" 10/05/2026 ")));
        cek("D03 kosong = null", FormatUtil.parseTanggal("  ") == null && FormatUtil.parseTanggal(null) == null);
        tolak("D04 format salah", "dd/MM/yyyy", () -> FormatUtil.parseTanggal("2026-05-10"));
        tolak("D05 tanggal fiktif 31/02", "tidak valid", () -> FormatUtil.parseTanggal("31/02/2026"));
        tolak("D06 bukan angka", "tidak valid", () -> FormatUtil.parseTanggal("abc"));
        cek("D07 format rupiah", "Rp 1.500.000".equals(FormatUtil.formatRupiah(1500000)));
        cek("D08 parse rupiah", FormatUtil.parseRupiah("Rp 1.500.000") == 1500000);
    }

    private static void ujiCsv() throws Exception {
        System.out.println("== CsvExporter ==");
        File dir = Files.createTempDirectory("csvtest").toFile();
        String[] header = {"No", "Keluhan", "Total"};
        List<String[]> baris = new ArrayList<>();
        baris.add(new String[]{"#1", "Rem; blong", "Rp 50.000"});
        baris.add(new String[]{"#2", "Bunyi \"tek\"", "Rp 10.000"});
        baris.add(new String[]{"#3", "Baris\nbaru", null});

        File csv = new File(dir, "a.csv");
        CsvExporter.eksporKe(csv, header, baris);
        String isi = new String(Files.readAllBytes(csv.toPath()), StandardCharsets.UTF_8);
        cek("C01 berisi BOM UTF-8", isi.startsWith("\uFEFF"));
        cek("C02 header dipisah titik koma", isi.contains("No;Keluhan;Total\r\n"));
        cek("C18 csv diawali petunjuk pemisah agar Excel memecah kolom di semua pengaturan regional",
                isi.startsWith("﻿sep=;\r\nNo;Keluhan;Total\r\n"));
        cek("C03 sel berisi titik koma dikutip", isi.contains("#1;\"Rem; blong\";Rp 50.000"));
        cek("C04 kutip digandakan", isi.contains("\"Bunyi \"\"tek\"\"\""));
        cek("C05 baris baru dalam sel dikutip", isi.contains("\"Baris\nbaru\""));
        cek("C06 sel null menjadi kosong", isi.contains("\"Baris\nbaru\";"));

        File txt = new File(dir, "a.TXT");
        CsvExporter.eksporKe(txt, header, baris);
        String isiTxt = new String(Files.readAllBytes(txt.toPath()), StandardCharsets.UTF_8);
        cek("C07 txt berupa tabel sejajar tanpa tab (ekstensi tidak peka huruf besar)",
                isiTxt.contains("No  Keluhan") && !isiTxt.contains("\t"));
        cek("C08 txt tidak memakai kutip dan baris baru jadi spasi", isiTxt.contains("Baris baru"));
        cek("C15 txt memuat garis pemisah di bawah header", isiTxt.contains("--  -----------  ---------\r\n"));
        cek("C16 txt: kolom rupiah rata kanan, teks rata kiri", isiTxt.contains("#1  Rem; blong   Rp 50.000\r\n"));
        String[] barisTxt = isiTxt.substring(1).split("\r\n");
        boolean samaPanjang = barisTxt.length == 5;
        for (String b : barisTxt) {
            samaPanjang &= b.length() == barisTxt[0].length();
        }
        cek("C17 txt: semua baris sama panjang sehingga kolom lurus", samaPanjang);
        cek("C19 txt tidak memakai baris petunjuk pemisah", !isiTxt.contains("sep="));

        String[] headerTgl = {"Tanggal", "Keluhan"};
        List<String[]> barisTgl = new ArrayList<>();
        barisTgl.add(new String[]{"01/12/2026 08:37", "rem"});
        barisTgl.add(new String[]{"05/12/2026", "01/12 cek"});
        File csvTgl = new File(dir, "tgl.csv");
        CsvExporter.eksporKe(csvTgl, headerTgl, barisTgl);
        String isiTgl = new String(Files.readAllBytes(csvTgl.toPath()), StandardCharsets.UTF_8);
        cek("C20 csv: tanggal dan jam ditulis sebagai teks agar Excel tidak mengubahnya",
                isiTgl.contains("\"=\"\"01/12/2026 08:37\"\"\";rem"));
        cek("C21 csv: tanggal tanpa jam juga ditulis sebagai teks", isiTgl.contains("\"=\"\"05/12/2026\"\"\";"));
        cek("C22 csv: teks lain yang hanya mirip tanggal tidak diubah", isiTgl.contains(";01/12 cek"));
        File txtTgl = new File(dir, "tgl.txt");
        CsvExporter.eksporKe(txtTgl, headerTgl, barisTgl);
        String isiTxtTgl = new String(Files.readAllBytes(txtTgl.toPath()), StandardCharsets.UTF_8);
        cek("C23 txt: tanggal ditulis apa adanya", isiTxtTgl.contains("01/12/2026 08:37") && !isiTxtTgl.contains("="));

        tolak("C09 ekstensi tidak didukung", "harus .csv atau .txt", () -> CsvExporter.eksporKe(new File(dir, "a.xlsx"), header, baris));
        tolak("C10 data kosong", "Tidak ada data", () -> CsvExporter.eksporKe(new File(dir, "b.csv"), header, new ArrayList<>()));
        tolak("C11 header kosong", "Header", () -> CsvExporter.eksporKe(new File(dir, "b.csv"), new String[0], baris));
        tolak("C12 berkas null", "belum dipilih", () -> CsvExporter.eksporKe(null, header, baris));
        tolak("C13 folder tujuan tidak ada", "Gagal menulis",
                () -> CsvExporter.eksporKe(new File(dir, "tidakada/x.csv"), header, baris));
        cek("C14 data tidak valid tidak membuat berkas", !new File(dir, "b.csv").exists());

        for (File f : dir.listFiles()) {
            f.delete();
        }
        dir.delete();
        System.out.println("  (header uji: " + Arrays.toString(header) + ")");
    }

    @FunctionalInterface
    private interface Aksi {
        void jalankan() throws Exception;
    }

    private static void tolak(String nama, String potongan, Aksi aksi) {
        try {
            aksi.jalankan();
            cek(nama + " (seharusnya ditolak)", false);
        } catch (BusinessException e) {
            cek(nama + " -> \"" + e.getMessage() + "\"", e.getMessage() != null && e.getMessage().contains(potongan));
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
