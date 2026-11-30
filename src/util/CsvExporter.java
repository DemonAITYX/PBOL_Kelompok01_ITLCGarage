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

/**
 * Mengekspor data tabel ke berkas teks. Ekstensi .csv memakai pemisah titik koma
 * (terbaca benar oleh Excel berlokal Indonesia), ekstensi .txt memakai tab.
 * Berkas ditulis UTF-8 dengan BOM agar karakter terbaca benar di Excel.
 * Kelas utilitas, tidak untuk di-instansiasi.
 */
public final class CsvExporter {

    private static final char PEMISAH_CSV = ';';
    private static final char PEMISAH_TXT = '\t';

    private CsvExporter() {
    }

    /**
     * Menulis header dan baris ke berkas. Pemisah dipilih dari ekstensi berkas.
     *
     * @throws BusinessException jika data/berkas kosong, ekstensi tidak didukung, atau gagal menulis
     */
    public static void eksporKe(File berkas, String[] header, List<String[]> baris) throws BusinessException {
        if (berkas == null) {
            throw new BusinessException("Berkas tujuan belum dipilih.");
        }
        String nama = berkas.getName().toLowerCase(Locale.ROOT);
        if (nama.endsWith(".csv")) {
            tulis(berkas, header, baris, PEMISAH_CSV);
        } else if (nama.endsWith(".txt")) {
            tulis(berkas, header, baris, PEMISAH_TXT);
        } else {
            throw new BusinessException("Ekstensi berkas harus .csv atau .txt.");
        }
    }

    // Overloading: pemisah ditentukan sendiri oleh pemanggil
    public static void tulis(File berkas, String[] header, List<String[]> baris, char pemisah)
            throws BusinessException {
        if (header == null || header.length == 0) {
            throw new BusinessException("Header tabel kosong, tidak ada yang diekspor.");
        }
        if (baris == null || baris.isEmpty()) {
            throw new BusinessException("Tidak ada data untuk diekspor.");
        }
        try (Writer w = new OutputStreamWriter(new FileOutputStream(berkas), StandardCharsets.UTF_8)) {
            w.write('\uFEFF');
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

    /** Sel berisi pemisah, tanda kutip, atau baris baru dibungkus kutip; kutip digandakan. */
    static String escape(String nilai, char pemisah) {
        if (nilai == null) {
            return "";
        }
        boolean perluKutip = nilai.indexOf(pemisah) >= 0 || nilai.indexOf('"') >= 0
                || nilai.indexOf('\n') >= 0 || nilai.indexOf('\r') >= 0;
        if (pemisah == PEMISAH_TXT) {
            // Berkas txt tidak memakai kutip: tab dan baris baru diganti spasi
            return nilai.replace('\t', ' ').replace('\r', ' ').replace('\n', ' ');
        }
        // Sel berawalan = + - @ dibaca Excel sebagai rumus; awalan apostrof menjadikannya teks biasa
        if (!nilai.isEmpty() && "=+-@".indexOf(nilai.charAt(0)) >= 0) {
            nilai = "'" + nilai;
        }
        return perluKutip ? "\"" + nilai.replace("\"", "\"\"") + "\"" : nilai;
    }
}
