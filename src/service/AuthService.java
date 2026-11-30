package service;

import dao.UserDAO;
import exception.BusinessException;
import model.User;
import util.Validasi;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import java.util.List;

/**
 * Aturan bisnis autentikasi: validasi input, verifikasi password (SHA-256),
 * dan penyimpanan sesi pengguna yang sedang login.
 */
public class AuthService {

    private static final int MIN_PASSWORD_LENGTH = 6;

    private final UserDAO userDAO;
    private User currentUser;

    public AuthService() {
        this(new UserDAO());
    }

    // Overloading: memudahkan pengujian dengan DAO pengganti
    public AuthService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    /** Login; mengembalikan user dan menyimpannya sebagai sesi aktif. */
    public User login(String username, String password) throws BusinessException {
        if (isBlank(username) || isBlank(password)) {
            throw new BusinessException("Username dan password wajib diisi.");
        }
        try {
            User user = userDAO.findByUsername(username.trim());
            // Pesan sengaja sama agar tidak membocorkan username mana yang valid
            if (user == null || !user.getPasswordHash().equals(hash(password))) {
                throw new BusinessException("Username atau password salah.");
            }
            currentUser = user;
            return user;
        } catch (SQLException e) {
            throw new BusinessException(
                    "Gagal mengakses database saat login. Pastikan MySQL berjalan dan db.properties sudah benar.", e);
        }
    }

    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    /** Daftar seluruh pengguna (hanya ADMIN yang boleh). */
    public List<User> getAllUsers() throws BusinessException {
        pastikanAdmin("melihat daftar pengguna");
        try {
            return userDAO.findAll();
        } catch (SQLException e) {
            throw new BusinessException("Gagal memuat daftar pengguna.", e);
        }
    }

    /**
     * Mengubah nama, role, dan (opsional) password pengguna. Password baru kosong berarti
     * password lama dipertahankan. Admin tidak boleh menurunkan role akunnya sendiri.
     */
    public void ubahUser(int id, String namaLengkap, String role, String passwordBaru)
            throws BusinessException {
        pastikanAdmin("mengubah pengguna");
        if (isBlank(namaLengkap)) {
            throw new BusinessException("Nama lengkap wajib diisi.");
        }
        Validasi.maksimalKarakter(namaLengkap, 100, "Nama lengkap");
        if (!User.ROLE_ADMIN.equals(role) && !User.ROLE_KASIR.equals(role)) {
            throw new BusinessException("Role tidak valid.");
        }
        boolean ganti = !isBlank(passwordBaru);
        if (ganti && passwordBaru.length() < MIN_PASSWORD_LENGTH) {
            throw new BusinessException("Password minimal " + MIN_PASSWORD_LENGTH + " karakter.");
        }
        if (id == currentUser.getId() && !User.ROLE_ADMIN.equals(role)) {
            throw new BusinessException("Role akun yang sedang dipakai tidak boleh diturunkan.");
        }
        try {
            User user = userDAO.findById(id);
            if (user == null) {
                throw new BusinessException("Pengguna tidak ditemukan.");
            }
            user.setNamaLengkap(namaLengkap.trim());
            user.setRole(role);
            if (ganti) {
                user.setPasswordHash(hash(passwordBaru));
            }
            userDAO.update(user);
        } catch (SQLException e) {
            throw new BusinessException("Gagal mengubah pengguna.", e);
        }
    }

    /** Menghapus pengguna. Akun yang sedang dipakai tidak boleh dihapus. */
    public void hapusUser(int id) throws BusinessException {
        pastikanAdmin("menghapus pengguna");
        if (id == currentUser.getId()) {
            throw new BusinessException("Akun yang sedang dipakai tidak boleh dihapus.");
        }
        try {
            if (!userDAO.delete(id)) {
                throw new BusinessException("Pengguna tidak ditemukan.");
            }
        } catch (SQLException e) {
            throw new BusinessException("Gagal menghapus pengguna.", e);
        }
    }

    /** Mendaftarkan user baru (hanya ADMIN yang boleh). */
    public User register(String username, String password, String namaLengkap, String role)
            throws BusinessException {
        if (currentUser == null || !currentUser.isAdmin()) {
            throw new BusinessException("Hanya admin yang dapat menambah pengguna.");
        }
        if (isBlank(username) || isBlank(namaLengkap)) {
            throw new BusinessException("Username dan nama lengkap wajib diisi.");
        }
        Validasi.maksimalKarakter(username, 50, "Username");
        Validasi.maksimalKarakter(namaLengkap, 100, "Nama lengkap");
        if (isBlank(password) || password.length() < MIN_PASSWORD_LENGTH) {
            throw new BusinessException("Password minimal " + MIN_PASSWORD_LENGTH + " karakter.");
        }
        if (!User.ROLE_ADMIN.equals(role) && !User.ROLE_KASIR.equals(role)) {
            throw new BusinessException("Role tidak valid.");
        }
        try {
            if (userDAO.findByUsername(username.trim()) != null) {
                throw new BusinessException("Username '" + username.trim() + "' sudah dipakai.");
            }
            User user = new User(username.trim(), hash(password), namaLengkap.trim(), role);
            userDAO.insert(user);
            return user;
        } catch (SQLException e) {
            throw new BusinessException("Gagal menyimpan pengguna baru.", e);
        }
    }

    /** SHA-256 heksadesimal. Gunakan juga untuk membuat hash di seed.sql. */
    public static String hash(String plain) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(plain.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 tidak tersedia", e);
        }
    }

    private void pastikanAdmin(String aksi) throws BusinessException {
        if (currentUser == null || !currentUser.isAdmin()) {
            throw new BusinessException("Hanya admin yang dapat " + aksi + ".");
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
