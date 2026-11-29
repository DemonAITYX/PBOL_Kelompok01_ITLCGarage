package dao;

import model.Sparepart;
import util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Akses data tabel sparepart via JDBC. Tanpa logika bisnis dan tanpa UI.
 * Kolom: id, kode, nama, harga, stok.
 */
public class SparepartDAO implements CrudRepository<Sparepart> {

    private static final String COLUMNS = "id, kode, nama, harga, stok";

    @Override
    public void insert(Sparepart sp) throws SQLException {
        String sql = "INSERT INTO sparepart (kode, nama, harga, stok) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, sp.getKode());
            ps.setString(2, sp.getNama());
            ps.setDouble(3, sp.getHarga());
            ps.setInt(4, sp.getStok());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    sp.setId(keys.getInt(1));
                }
            }
        }
    }

    @Override
    public boolean update(Sparepart sp) throws SQLException {
        String sql = "UPDATE sparepart SET kode = ?, nama = ?, harga = ?, stok = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sp.getKode());
            ps.setString(2, sp.getNama());
            ps.setDouble(3, sp.getHarga());
            ps.setInt(4, sp.getStok());
            ps.setInt(5, sp.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM sparepart WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Sparepart findById(int id) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM sparepart WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    @Override
    public List<Sparepart> findAll() throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM sparepart ORDER BY id";
        List<Sparepart> result = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    /** @return sparepart dengan kode tsb, atau null jika tidak ada */
    public Sparepart findByKode(String kode) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM sparepart WHERE kode = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /** @return sparepart dengan stok kurang dari atau sama dengan batas, tersedikit lebih dulu */
    public List<Sparepart> findStokDibawah(int batas) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM sparepart WHERE stok <= ? ORDER BY stok, id";
        List<Sparepart> result = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, batas);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }
        return result;
    }

    /**
     * Mengubah stok secara atomik di sisi database (stok = stok + delta).
     * Klausa WHERE menjamin stok tidak pernah negatif, bahkan saat ada akses bersamaan.
     *
     * @param delta positif untuk menambah, negatif untuk mengurangi
     * @return false jika id tidak ada atau stok akan menjadi negatif
     */
    public boolean updateStok(int id, int delta) throws SQLException {
        String sql = "UPDATE sparepart SET stok = stok + ? WHERE id = ? AND stok + ? >= 0";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, delta);
            ps.setInt(2, id);
            ps.setInt(3, delta);
            return ps.executeUpdate() > 0;
        }
    }

    private Sparepart mapRow(ResultSet rs) throws SQLException {
        return new Sparepart(
                rs.getInt("id"),
                rs.getString("kode"),
                rs.getString("nama"),
                rs.getDouble("harga"),
                rs.getInt("stok"));
    }
}
