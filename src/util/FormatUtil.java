package util;

import exception.BusinessException;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

/**
 * Utilitas format tampilan: rupiah dan tanggal berformat Indonesia.
 * Kelas utilitas, tidak untuk di-instansiasi.
 */
public final class FormatUtil {

    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMAT_TANGGAL_WAKTU = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // "uuuu" + STRICT agar tanggal fiktif seperti 31/02/2026 ditolak, bukan dibulatkan
    private static final DateTimeFormatter FORMAT_TANGGAL_STRICT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private FormatUtil() {
    }

    /** 1500000 -> "Rp 1.500.000" (tanpa desimal, pemisah ribuan titik). */
    public static String formatRupiah(double nilai) {
        DecimalFormatSymbols simbol = new DecimalFormatSymbols(Locale.ROOT);
        simbol.setGroupingSeparator('.');
        simbol.setDecimalSeparator(',');
        DecimalFormat df = new DecimalFormat("#,##0", simbol);
        String hasil = df.format(Math.abs(nilai));
        return (nilai < 0 ? "-Rp " : "Rp ") + hasil;
    }

    /**
     * Membaca input pengguna menjadi angka. Menerima "1500000", "1.500.000" atau "Rp 1.500.000".
     *
     * @throws BusinessException jika kosong atau bukan angka
     */
    public static double parseRupiah(String teks) throws BusinessException {
        if (teks == null || teks.trim().isEmpty()) {
            throw new BusinessException("Nominal wajib diisi.");
        }
        String bersih = teks.trim().replace("Rp", "").replace(" ", "").replace(".", "");
        try {
            return Double.parseDouble(bersih.replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new BusinessException("Nominal '" + teks.trim() + "' bukan angka yang valid.", e);
        }
    }

    /**
     * Membaca tanggal berformat dd/MM/yyyy dari input pengguna.
     *
     * @return tanggal, atau null jika teks kosong (artinya tanpa batas)
     * @throws BusinessException jika formatnya salah atau tanggalnya tidak ada di kalender
     */
    public static LocalDate parseTanggal(String teks) throws BusinessException {
        if (teks == null || teks.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(teks.trim(), FORMAT_TANGGAL_STRICT);
        } catch (DateTimeParseException e) {
            throw new BusinessException("Tanggal '" + teks.trim() + "' tidak valid. Gunakan format dd/MM/yyyy.", e);
        }
    }

    public static String formatTanggal(LocalDate tanggal) {
        return tanggal == null ? "-" : tanggal.format(FORMAT_TANGGAL);
    }

    public static String formatTanggalWaktu(LocalDateTime waktu) {
        return waktu == null ? "-" : waktu.format(FORMAT_TANGGAL_WAKTU);
    }
}
