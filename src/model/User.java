package model;

/**
 * Entity pengguna aplikasi (login). Password disimpan sebagai hash.
 */
public class User extends AbstractEntity {

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_KASIR = "KASIR";

    private String username;
    private String passwordHash;
    private String namaLengkap;
    private String role;

    public User() {
        this(0, "", "", "", ROLE_KASIR);
    }

    // Overloading: untuk data baru (belum punya id)
    public User(String username, String passwordHash, String namaLengkap, String role) {
        this(0, username, passwordHash, namaLengkap, role);
    }

    public User(int id, String username, String passwordHash, String namaLengkap, String role) {
        super(id);
        this.username = username;
        this.passwordHash = passwordHash;
        this.namaLengkap = namaLengkap;
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isAdmin() {
        return ROLE_ADMIN.equals(role);
    }

    @Override
    public String getDisplayName() {
        return namaLengkap + " (" + username + ")";
    }
}
