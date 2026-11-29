package dao;

import model.Mekanik;
import util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Akses data tabel mekanik via JDBC. Tanpa logika bisnis dan tanpa UI.
 * Kolom: id, nama, no_hp, spesialisasi.
 */
public class MekanikDAO implements CrudRepository<Mekanik> {

    private static final String COLUMNS = "id, nama, no_hp, spesialisasi";

    @Override
    public void insert(Mekanik m) throws SQLException {
        String sql = "INSERT INTO mekanik (nama, no_hp, spesialisasi) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getNama());
            ps.setString(2, m.getNoHp());
            ps.setString(3, m.getSpesialisasi());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    m.setId(keys.getInt(1));
                }
            }
        }
    }

    @Override
    public boolean update(Mekanik m) throws SQLException {
        String sql = "UPDATE mekanik SET nama = ?, no_hp = ?, spesialisasi = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNama());
            ps.setString(2, m.getNoHp());
            ps.setString(3, m.getSpesialisasi());
            ps.setInt(4, m.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM mekanik WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Mekanik findById(int id) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM mekanik WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    @Override
    public List<Mekanik> findAll() throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM mekanik ORDER BY id";
        List<Mekanik> result = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    private Mekanik mapRow(ResultSet rs) throws SQLException {
        return new Mekanik(
                rs.getInt("id"),
                rs.getString("nama"),
                rs.getString("no_hp"),
                rs.getString("spesialisasi"));
    }
}
