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

public final class FormatUtil {

    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMAT_TANGGAL_WAKTU = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static final DateTimeFormatter FORMAT_TANGGAL_STRICT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private FormatUtil() {
    }

    public static String formatRupiah(double nilai) {
        DecimalFormatSymbols simbol = new DecimalFormatSymbols(Locale.ROOT);
        simbol.setGroupingSeparator('.');
        simbol.setDecimalSeparator(',');
        DecimalFormat df = new DecimalFormat("#,##0", simbol);
        long bulat = Math.round(Math.abs(nilai));
        return (nilai < 0 && bulat != 0 ? "-Rp " : "Rp ") + df.format(bulat);
    }

    public static double parseRupiah(String teks) throws BusinessException {
        if (teks == null || teks.trim().isEmpty()) {
            throw new BusinessException("Nominal wajib diisi.");
        }
        String bersih = teks.trim().replace("Rp", "").replace(" ", "").replace(".", "");
        if (!bersih.matches("-?\\d+(,\\d+)?")) {
            throw new BusinessException("Nominal '" + teks.trim() + "' bukan angka yang valid.");
        }
        return Double.parseDouble(bersih.replace(',', '.'));
    }

    public static String formatInput(double nilai) {
        if (nilai == Math.rint(nilai) && Math.abs(nilai) < 1e15) {
            return String.valueOf((long) nilai);
        }
        return String.valueOf(nilai).replace('.', ',');
    }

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
