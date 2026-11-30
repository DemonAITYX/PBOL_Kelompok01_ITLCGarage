package dao;

import model.DetailServis;
import model.OrderServis;
import util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Akses data tabel order_servis via JDBC.
 * Kolom: id, id_pelanggan, id_kendaraan, id_mekanik, tanggal, keluhan, biaya_jasa, total_biaya, status.
 */
public class OrderServisDAO implements CrudRepository<OrderServis> {

    private static final String COLUMNS =
            "id, id_pelanggan, id_kendaraan, id_mekanik, tanggal, keluhan, biaya_jasa, total_biaya, status";

    private final DetailServisDAO detailDAO = new DetailServisDAO();

    /**
     * Menyimpan order beserta seluruh detailnya dalam SATU transaksi database,
     * sekaligus memotong stok tiap sparepart. Jika salah satu langkah gagal
     * (termasuk stok tidak cukup), semuanya di-rollback.
     */
    @Override
    public void insert(OrderServis order) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean autoCommitSemula = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                insertHeader(conn, order);
                for (DetailServis d : order.getDetails()) {
                    d.setIdOrder(order.getId());
                    if (!kurangiStok(conn, d.getIdSparepart(), d.getJumlah())) {
                        throw new SQLException("Stok tidak cukup untuk sparepart id " + d.getIdSparepart());
                    }
                    detailDAO.insert(conn, d);
                }
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                order.setId(0);
                throw e;
            } finally {
                conn.setAutoCommit(autoCommitSemula);
            }
        }
    }

    /** Hanya mengubah data header. Detail dan stok tidak disentuh. */
    @Override
    public boolean update(OrderServis order) throws SQLException {
        String sql = "UPDATE order_servis SET id_pelanggan = ?, id_kendaraan = ?, id_mekanik = ?, "
                + "tanggal = ?, keluhan = ?, biaya_jasa = ?, total_biaya = ?, status = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, order.getIdPelanggan());
            ps.setInt(2, order.getIdKendaraan());
            ps.setInt(3, order.getIdMekanik());
            ps.setTimestamp(4, Timestamp.valueOf(order.getTanggal()));
            ps.setString(5, order.getKeluhan());
            ps.setDouble(6, order.getBiayaJasa());
            ps.setDouble(7, order.getTotalBiaya());
            ps.setString(8, order.getStatus());
            ps.setInt(9, order.getId());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Mengubah status hanya jika status saat ini masih {@code statusLama}, sehingga dua pengguna yang
     * mengubah order yang sama tidak saling menimpa (mis. SELESAI kembali menjadi PROSES).
     *
     * @return false jika order tidak ada atau statusnya sudah berubah
     */
    public boolean updateStatus(int id, String statusLama, String statusBaru) throws SQLException {
        String sql = "UPDATE order_servis SET status = ? WHERE id = ? AND status = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statusBaru);
            ps.setInt(2, id);
            ps.setString(3, statusLama);
            return ps.executeUpdate() > 0;
        }
    }

    /** Menghapus detail lalu header dalam satu transaksi. Stok TIDAK dikembalikan. */
    @Override
    public boolean delete(int id) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean autoCommitSemula = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                detailDAO.deleteByOrder(conn, id);
                boolean terhapus;
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM order_servis WHERE id = ?")) {
                    ps.setInt(1, id);
                    terhapus = ps.executeUpdate() > 0;
                }
                conn.commit();
                return terhapus;
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(autoCommitSemula);
            }
        }
    }

    /** @return order lengkap dengan detailnya, atau null jika tidak ada */
    @Override
    public OrderServis findById(int id) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM order_servis WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                OrderServis order = mapRow(rs);
                order.setDetails(detailDAO.findByOrder(conn, id));
                return order;
            }
        }
    }

    /** @return semua order terbaru dulu. Hanya header; detail tidak dimuat. */
    @Override
    public List<OrderServis> findAll() throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM order_servis ORDER BY tanggal DESC, id DESC";
        List<OrderServis> result = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public List<OrderServis> findByStatus(String status) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM order_servis WHERE status = ? ORDER BY tanggal DESC, id DESC";
        List<OrderServis> result = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }
        return result;
    }

    private void insertHeader(Connection conn, OrderServis order) throws SQLException {
        String sql = "INSERT INTO order_servis (id_pelanggan, id_kendaraan, id_mekanik, tanggal, keluhan, "
                + "biaya_jasa, total_biaya, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, order.getIdPelanggan());
            ps.setInt(2, order.getIdKendaraan());
            ps.setInt(3, order.getIdMekanik());
            ps.setTimestamp(4, Timestamp.valueOf(order.getTanggal()));
            ps.setString(5, order.getKeluhan());
            ps.setDouble(6, order.getBiayaJasa());
            ps.setDouble(7, order.getTotalBiaya());
            ps.setString(8, order.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    order.setId(keys.getInt(1));
                }
            }
        }
    }

    /**
     * Potong stok pada koneksi transaksi yang sama. Klausa WHERE menjamin stok tidak minus.
     * Sengaja tidak memakai SparepartDAO.updateStok karena metode itu membuka koneksi sendiri
     * sehingga tidak ikut ter-rollback.
     */
    private boolean kurangiStok(Connection conn, int idSparepart, int jumlah) throws SQLException {
        String sql = "UPDATE sparepart SET stok = stok - ? WHERE id = ? AND stok >= ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jumlah);
            ps.setInt(2, idSparepart);
            ps.setInt(3, jumlah);
            return ps.executeUpdate() > 0;
        }
    }

    private OrderServis mapRow(ResultSet rs) throws SQLException {
        return new OrderServis(
                rs.getInt("id"),
                rs.getInt("id_pelanggan"),
                rs.getInt("id_kendaraan"),
                rs.getInt("id_mekanik"),
                rs.getTimestamp("tanggal").toLocalDateTime(),
                rs.getString("keluhan"),
                rs.getDouble("biaya_jasa"),
                rs.getDouble("total_biaya"),
                rs.getString("status"));
    }
}
