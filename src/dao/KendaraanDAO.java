package dao;

import model.Kendaraan;
import util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Akses data tabel kendaraan via JDBC. Tanpa logika bisnis dan tanpa UI.
 * Kolom: id, id_pelanggan, no_polisi, merk, tipe, tahun. Nama pemilik diambil lewat JOIN.
 */
public class KendaraanDAO implements CrudRepository<Kendaraan> {

    private static final String SELECT_JOIN =
            "SELECT k.id, k.id_pelanggan, p.nama AS nama_pelanggan, k.no_polisi, k.merk, k.tipe, k.tahun "
            + "FROM kendaraan k JOIN pelanggan p ON p.id = k.id_pelanggan ";

    @Override
    public void insert(Kendaraan k) throws SQLException {
        String sql = "INSERT INTO kendaraan (id_pelanggan, no_polisi, merk, tipe, tahun) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isiParameter(ps, k);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    k.setId(keys.getInt(1));
                }
            }
        }
    }

    @Override
    public boolean update(Kendaraan k) throws SQLException {
        String sql = "UPDATE kendaraan SET id_pelanggan = ?, no_polisi = ?, merk = ?, tipe = ?, tahun = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            isiParameter(ps, k);
            ps.setInt(6, k.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM kendaraan WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Kendaraan findById(int id) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_JOIN + "WHERE k.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    @Override
    public List<Kendaraan> findAll() throws SQLException {
        List<Kendaraan> result = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_JOIN + "ORDER BY k.id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public List<Kendaraan> findByPelanggan(int idPelanggan) throws SQLException {
        List<Kendaraan> result = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_JOIN + "WHERE k.id_pelanggan = ? ORDER BY k.id")) {
            ps.setInt(1, idPelanggan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }
        return result;
    }

    /** @return kendaraan dengan nomor polisi tsb, atau null jika tidak ada */
    public Kendaraan findByNoPolisi(String noPolisi) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_JOIN + "WHERE k.no_polisi = ?")) {
            ps.setString(1, noPolisi);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    private void isiParameter(PreparedStatement ps, Kendaraan k) throws SQLException {
        ps.setInt(1, k.getIdPelanggan());
        ps.setString(2, k.getNoPolisi());
        ps.setString(3, k.getMerk());
        ps.setString(4, k.getTipe());
        ps.setInt(5, k.getTahun());
    }

    private Kendaraan mapRow(ResultSet rs) throws SQLException {
        return new Kendaraan(
                rs.getInt("id"),
                rs.getInt("id_pelanggan"),
                rs.getString("nama_pelanggan"),
                rs.getString("no_polisi"),
                rs.getString("merk"),
                rs.getString("tipe"),
                rs.getInt("tahun"));
    }
}
