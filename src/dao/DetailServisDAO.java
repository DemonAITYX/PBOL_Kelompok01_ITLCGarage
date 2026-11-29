package dao;

import model.DetailServis;
import util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Akses data tabel detail_servis via JDBC.
 * Kolom: id, id_order, id_sparepart, jumlah, harga_satuan (subtotal dihitung di model).
 * Metode yang menerima Connection dipakai OrderServisDAO agar ikut dalam satu transaksi.
 */
public class DetailServisDAO implements CrudRepository<DetailServis> {

    private static final String SELECT_JOIN =
            "SELECT d.id, d.id_order, d.id_sparepart, s.nama, d.jumlah, d.harga_satuan "
            + "FROM detail_servis d JOIN sparepart s ON s.id = d.id_sparepart ";

    @Override
    public void insert(DetailServis detail) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            insert(conn, detail);
        }
    }

    /** Insert memakai koneksi milik pemanggil (tidak ditutup di sini). */
    public void insert(Connection conn, DetailServis detail) throws SQLException {
        String sql = "INSERT INTO detail_servis (id_order, id_sparepart, jumlah, harga_satuan) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, detail.getIdOrder());
            ps.setInt(2, detail.getIdSparepart());
            ps.setInt(3, detail.getJumlah());
            ps.setDouble(4, detail.getHargaSatuan());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    detail.setId(keys.getInt(1));
                }
            }
        }
    }

    @Override
    public boolean update(DetailServis detail) throws SQLException {
        String sql = "UPDATE detail_servis SET id_sparepart = ?, jumlah = ?, harga_satuan = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, detail.getIdSparepart());
            ps.setInt(2, detail.getJumlah());
            ps.setDouble(3, detail.getHargaSatuan());
            ps.setInt(4, detail.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM detail_servis WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /** Menghapus semua detail milik satu order, memakai koneksi milik pemanggil. */
    public void deleteByOrder(Connection conn, int idOrder) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM detail_servis WHERE id_order = ?")) {
            ps.setInt(1, idOrder);
            ps.executeUpdate();
        }
    }

    @Override
    public DetailServis findById(int id) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_JOIN + "WHERE d.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    @Override
    public List<DetailServis> findAll() throws SQLException {
        List<DetailServis> result = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_JOIN + "ORDER BY d.id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public List<DetailServis> findByOrder(int idOrder) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return findByOrder(conn, idOrder);
        }
    }

    public List<DetailServis> findByOrder(Connection conn, int idOrder) throws SQLException {
        List<DetailServis> result = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(SELECT_JOIN + "WHERE d.id_order = ? ORDER BY d.id")) {
            ps.setInt(1, idOrder);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }
        return result;
    }

    private DetailServis mapRow(ResultSet rs) throws SQLException {
        return new DetailServis(
                rs.getInt("id"),
                rs.getInt("id_order"),
                rs.getInt("id_sparepart"),
                rs.getString("nama"),
                rs.getInt("jumlah"),
                rs.getDouble("harga_satuan"));
    }
}
