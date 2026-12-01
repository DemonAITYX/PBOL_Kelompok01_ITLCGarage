package util;

import exception.BusinessException;

import java.io.File;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public final class CsvExporter {

    private static final char PEMISAH_CSV = ';';
    private static final char PEMISAH_TXT = '\t';
    private static final String JARAK = "  ";
    private static final Pattern ANGKA = Pattern.compile("-?(Rp )?[0-9][0-9.,]*");
    private static final Pattern TANGGAL = Pattern.compile("[0-9]{2}/[0-9]{2}/[0-9]{4}( [0-9]{2}:[0-9]{2})?");

    private CsvExporter() {
    }

    public static void eksporKe(File berkas, String[] header, List<String[]> baris) throws BusinessException {
        if (berkas == null) {
            throw new BusinessException("Berkas tujuan belum dipilih.");
        }
        String nama = berkas.getName().toLowerCase(Locale.ROOT);
        if (nama.endsWith(".csv")) {
            tulis(berkas, header, baris, PEMISAH_CSV);
        } else if (nama.endsWith(".txt")) {
            tulisSejajar(berkas, header, baris);
        } else {
            throw new BusinessException("Ekstensi berkas harus .csv atau .txt.");
        }
    }

    public static void tulis(File berkas, String[] header, List<String[]> baris, char pemisah)
            throws BusinessException {
        periksa(header, baris);
        try (Writer w = new OutputStreamWriter(new FileOutputStream(berkas), StandardCharsets.UTF_8)) {
            w.write('\uFEFF');
            if (pemisah != PEMISAH_TXT) {
                w.write("sep=" + pemisah + "\r\n");
            }
            w.write(gabung(header, pemisah));
            w.write("\r\n");
            for (String[] b : baris) {
                w.write(gabung(b, pemisah));
                w.write("\r\n");
            }
        } catch (IOException e) {
            throw new BusinessException("Gagal menulis berkas: " + e.getMessage(), e);
        }
    }

    private static void periksa(String[] header, List<String[]> baris) throws BusinessException {
        if (header == null || header.length == 0) {
            throw new BusinessException("Header tabel kosong, tidak ada yang diekspor.");
        }
        if (baris == null || baris.isEmpty()) {
            throw new BusinessException("Tidak ada data untuk diekspor.");
        }
    }

    private static void tulisSejajar(File berkas, String[] header, List<String[]> baris) throws BusinessException {
        periksa(header, baris);
        int kolom = header.length;
        String[][] sel = new String[baris.size() + 1][kolom];
        for (int c = 0; c < kolom; c++) {
            sel[0][c] = escape(header[c], PEMISAH_TXT);
        }
        for (int r = 0; r < baris.size(); r++) {
            String[] asal = baris.get(r);
            for (int c = 0; c < kolom; c++) {
                sel[r + 1][c] = c < asal.length ? escape(asal[c], PEMISAH_TXT) : "";
            }
        }
        int[] lebar = new int[kolom];
        boolean[] kanan = new boolean[kolom];
        for (int c = 0; c < kolom; c++) {
            boolean adaIsi = false;
            boolean semuaAngka = true;
            for (int r = 0; r < sel.length; r++) {
                lebar[c] = Math.max(lebar[c], panjang(sel[r][c]));
                if (r > 0 && !sel[r][c].isEmpty()) {
                    adaIsi = true;
                    semuaAngka &= ANGKA.matcher(sel[r][c]).matches();
                }
            }
            kanan[c] = adaIsi && semuaAngka;
        }
        StringBuilder garis = new StringBuilder();
        for (int c = 0; c < kolom; c++) {
            if (c > 0) {
                garis.append(JARAK);
            }
            garis.append("-".repeat(lebar[c]));
        }
        try (Writer w = new OutputStreamWriter(new FileOutputStream(berkas), StandardCharsets.UTF_8)) {
            w.write('﻿');
            w.write(susun(sel[0], lebar, kanan));
            w.write("\r\n");
            w.write(garis.toString());
            w.write("\r\n");
            for (int r = 1; r < sel.length; r++) {
                w.write(susun(sel[r], lebar, kanan));
                w.write("\r\n");
            }
        } catch (IOException e) {
            throw new BusinessException("Gagal menulis berkas: " + e.getMessage(), e);
        }
    }

    private static String susun(String[] sel, int[] lebar, boolean[] kanan) {
        StringBuilder sb = new StringBuilder();
        for (int c = 0; c < sel.length; c++) {
            if (c > 0) {
                sb.append(JARAK);
            }
            int sisa = lebar[c] - panjang(sel[c]);
            if (kanan[c]) {
                sb.append(" ".repeat(sisa)).append(sel[c]);
            } else {
                sb.append(sel[c]);
                if (c < sel.length - 1) {
                    sb.append(" ".repeat(sisa));
                }
            }
        }
        return sb.toString();
    }

    private static int panjang(String teks) {
        return teks.codePointCount(0, teks.length());
    }

    private static String gabung(String[] sel, char pemisah) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sel.length; i++) {
            if (i > 0) {
                sb.append(pemisah);
            }
            sb.append(escape(sel[i], pemisah));
        }
        return sb.toString();
    }

    static String escape(String nilai, char pemisah) {
        if (nilai == null) {
            return "";
        }
        boolean perluKutip = nilai.indexOf(pemisah) >= 0 || nilai.indexOf('"') >= 0
                || nilai.indexOf('\n') >= 0 || nilai.indexOf('\r') >= 0;
        if (pemisah == PEMISAH_TXT) {
            return nilai.replace('\t', ' ').replace('\r', ' ').replace('\n', ' ');
        }
        if (TANGGAL.matcher(nilai).matches()) {
            return "\"=\"\"" + nilai + "\"\"\"";
        }
        if (!nilai.isEmpty() && "=+-@".indexOf(nilai.charAt(0)) >= 0) {
            nilai = "'" + nilai;
        }
        return perluKutip ? "\"" + nilai.replace("\"", "\"\"") + "\"" : nilai;
    }
}
