package util;

import exception.BusinessException;

/**
 * Pemeriksaan input yang dipakai bersama oleh lapisan service.
 * Kelas utilitas, tidak untuk di-instansiasi.
 */
public final class Validasi {

    private Validasi() {
    }

    /**
     * Menolak teks yang lebih panjang dari kolom database. Panjang dihitung setelah dirapikan
     * (trim) dan per karakter, sama seperti VARCHAR di MySQL.
     */
    public static void maksimalKarakter(String teks, int batas, String namaBidang) throws BusinessException {
        if (teks == null) {
            return;
        }
        String rapi = teks.trim();
        if (rapi.codePointCount(0, rapi.length()) > batas) {
            throw new BusinessException(namaBidang + " maksimal " + batas + " karakter.");
        }
    }

    /** Menolak NaN dan tak hingga, yang lolos dari pemeriksaan "kurang dari nol". */
    public static void angkaValid(double nilai, String namaBidang) throws BusinessException {
        if (Double.isNaN(nilai) || Double.isInfinite(nilai)) {
            throw new BusinessException(namaBidang + " harus berupa angka yang valid.");
        }
    }
}
