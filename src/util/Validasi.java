package util;

import exception.BusinessException;

public final class Validasi {

    private Validasi() {
    }

    public static void maksimalKarakter(String teks, int batas, String namaBidang) throws BusinessException {
        if (teks == null) {
            return;
        }
        String rapi = teks.trim();
        if (rapi.codePointCount(0, rapi.length()) > batas) {
            throw new BusinessException(namaBidang + " maksimal " + batas + " karakter.");
        }
    }

    public static void angkaValid(double nilai, String namaBidang) throws BusinessException {
        if (Double.isNaN(nilai) || Double.isInfinite(nilai)) {
            throw new BusinessException(namaBidang + " harus berupa angka yang valid.");
        }
    }
}
