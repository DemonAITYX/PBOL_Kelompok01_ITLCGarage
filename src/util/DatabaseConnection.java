package util;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConnection {

    private static final String NAMA_FILE_KONFIG = "db.properties";
    private static final String KEY_URL = "db.url";
    private static final String KEY_USER = "db.user";
    private static final String KEY_PASSWORD = "db.password";

    private DatabaseConnection() {
    }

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
