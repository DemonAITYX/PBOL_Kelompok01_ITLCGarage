package dao;

import model.LaporanOrder;
import model.RekapMekanik;
import util.DatabaseConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Query baca-saja untuk laporan (JOIN order, pelanggan, kendaraan, mekanik).
 * Tanpa logika bisnis dan tanpa UI. Semua filter bersifat opsional:
 * dari/sampai bernilai null berarti tanpa batas, status null berarti semua status.
 */
public class LaporanDAO {

    private static final String SELECT_ORDER =
            "SELECT o.id, o.tanggal, p.nama AS nama_pelanggan, k.no_polisi, m.nama AS nama_mekanik, "
            + "o.keluhan, o.biaya_jasa, o.total_biaya, o.status "
            + "FROM order_servis o "
            + "JOIN pelanggan p ON p.id = o.id_pelanggan "
            + "JOIN kendaraan k ON k.id = o.id_kendaraan "
            + "JOIN mekanik m ON m.id = o.id_mekanik ";

    private static final String SELECT_REKAP =
            "SELECT m.id, m.nama, COUNT(o.id) AS jumlah_order, COALESCE(SUM(o.total_biaya), 0) AS total "
            + "FROM mekanik m JOIN order_servis o ON o.id_mekanik = m.id ";

    /** @return order sesuai filter, terbaru dulu */
    public List<LaporanOrder> cariOrder(LocalDate dari, LocalDate sampai, String status) throws SQLException {
        List<Object> param = new ArrayList<>();
        String sql = SELECT_ORDER + klausaWhere(dari, sampai, status, param)
                + " ORDER BY o.tanggal DESC, o.id DESC";
        List<LaporanOrder> hasil = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            isiParameter(ps, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new LaporanOrder(
                            rs.getInt("id"),
                            rs.getTimestamp("tanggal").toLocalDateTime(),
                            rs.getString("nama_pelanggan"),
                            rs.getString("no_polisi"),
                            rs.getString("nama_mekanik"),
                            rs.getString("keluhan"),
                            rs.getDouble("biaya_jasa"),
                            rs.getDouble("total_biaya"),
                            rs.getString("status")));
                }
            }
        }
        return hasil;
    }

    /** @return rekap per mekanik (hanya yang punya order sesuai filter), pendapatan terbesar dulu */
    public List<RekapMekanik> rekapPerMekanik(LocalDate dari, LocalDate sampai, String status)
            throws SQLException {
        List<Object> param = new ArrayList<>();
        String sql = SELECT_REKAP + klausaWhere(dari, sampai, status, param)
                + " GROUP BY m.id, m.nama ORDER BY total DESC, m.nama";
        List<RekapMekanik> hasil = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            isiParameter(ps, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new RekapMekanik(
                            rs.getInt("id"),
                            rs.getString("nama"),
                            rs.getInt("jumlah_order"),
                            rs.getDouble("total")));
                }
            }
        }
        return hasil;
    }

    /**
     * Membangun WHERE dengan placeholder dan mengisi daftar parameternya.
     * Rentang tanggal inklusif: sampai tanggal "sampai" pukul 23:59 (dibuat sebagai < hari berikutnya).
     */
    private String klausaWhere(LocalDate dari, LocalDate sampai, String status, List<Object> param) {
        List<String> syarat = new ArrayList<>();
        if (dari != null) {
            syarat.add("o.tanggal >= ?");
            param.add(Date.valueOf(dari));
        }
        if (sampai != null) {
            syarat.add("o.tanggal < ?");
            param.add(Date.valueOf(sampai.plusDays(1)));
        }
        if (status != null) {
            syarat.add("o.status = ?");
            param.add(status);
        }
        return syarat.isEmpty() ? "" : "WHERE " + String.join(" AND ", syarat);
    }

    private void isiParameter(PreparedStatement ps, List<Object> param) throws SQLException {
        for (int i = 0; i < param.size(); i++) {
            ps.setObject(i + 1, param.get(i));
        }
    }
}
