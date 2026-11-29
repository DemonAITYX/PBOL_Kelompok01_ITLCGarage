package util;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Pembuat koneksi JDBC tunggal untuk seluruh DAO.
 * Membaca konfigurasi dari file db.properties di folder kerja aplikasi
 * (salin dari db.properties.example dan isi sesuai lingkungan lokal).
 * Kelas utilitas, tidak untuk di-instansiasi.
 */
public final class DatabaseConnection {

    private static final String NAMA_FILE_KONFIG = "db.properties";
    private static final String KEY_URL = "db.url";
    private static final String KEY_USER = "db.user";
    private static final String KEY_PASSWORD = "db.password";

    private DatabaseConnection() {
    }

    /**
     * Membuka koneksi baru. Pemanggil bertanggung jawab menutupnya
     * (gunakan try-with-resources).
     *
     * @throws SQLException jika konfigurasi tidak ada atau database tidak bisa dihubungi
     */
    public static Connection getConnection() throws SQLException {
        Properties cfg = muatKonfigurasi();
        String url = cfg.getProperty(KEY_URL);
        String user = cfg.getProperty(KEY_USER, "");
        String password = cfg.getProperty(KEY_PASSWORD, "");
        if (url == null || url.trim().isEmpty()) {
            throw new SQLException("Properti '" + KEY_URL + "' belum diisi di " + NAMA_FILE_KONFIG + ".");
        }
        return DriverManager.getConnection(url, user, password);
    }

    private static Properties muatKonfigurasi() throws SQLException {
        Properties cfg = new Properties();
        try (InputStream in = new FileInputStream(NAMA_FILE_KONFIG)) {
            cfg.load(in);
        } catch (IOException e) {
            throw new SQLException("File " + NAMA_FILE_KONFIG + " tidak ditemukan atau tidak bisa dibaca. "
                    + "Salin db.properties.example menjadi db.properties.", e);
        }
        return cfg;
    }
}
