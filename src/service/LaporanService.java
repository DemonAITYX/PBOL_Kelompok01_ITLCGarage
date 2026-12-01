package service;

import dao.LaporanDAO;
import exception.BusinessException;
import model.LaporanOrder;
import model.OrderServis;
import model.RekapMekanik;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

public class LaporanService {

    public static final String SEMUA_STATUS = "SEMUA";

    private final LaporanDAO laporanDAO;

    public LaporanService() {
        this(new LaporanDAO());
    }

    // Overloading: memudahkan pengujian dengan DAO pengganti
    public LaporanService(LaporanDAO laporanDAO) {
        this.laporanDAO = laporanDAO;
    }

    public List<LaporanOrder> getRiwayat(LocalDate dari, LocalDate sampai, String status)
            throws BusinessException {
        String st = validasiFilter(dari, sampai, status);
        try {
            return laporanDAO.cariOrder(dari, sampai, st);
        } catch (SQLException e) {
            throw new BusinessException("Gagal memuat riwayat order.", e);
        }
    }

    public List<RekapMekanik> getRekapPerMekanik(LocalDate dari, LocalDate sampai, String status)
            throws BusinessException {
        String st = validasiFilter(dari, sampai, status);
        try {
            return laporanDAO.rekapPerMekanik(dari, sampai, st);
        } catch (SQLException e) {
            throw new BusinessException("Gagal memuat rekap mekanik.", e);
        }
    }

    public double hitungOmzet(List<LaporanOrder> daftar) {
        double omzet = 0;
        if (daftar != null) {
            for (LaporanOrder o : daftar) {
                omzet += o.getTotalBiaya();
            }
        }
        return omzet;
    }

    private String validasiFilter(LocalDate dari, LocalDate sampai, String status) throws BusinessException {
        if (dari != null && sampai != null && dari.isAfter(sampai)) {
            throw new BusinessException("Tanggal awal tidak boleh setelah tanggal akhir.");
        }
        if (status == null || status.trim().isEmpty() || SEMUA_STATUS.equalsIgnoreCase(status.trim())) {
            return null;
        }
        String st = status.trim().toUpperCase(Locale.ROOT);
        if (!OrderServis.STATUS_BARU.equals(st) && !OrderServis.STATUS_PROSES.equals(st)
                && !OrderServis.STATUS_SELESAI.equals(st)) {
            throw new BusinessException("Status tidak valid.");
        }
        return st;
    }
}
