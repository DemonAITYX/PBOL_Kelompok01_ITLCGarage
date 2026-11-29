package model;

/**
 * Entity pelanggan bengkel.
 */
public class Pelanggan extends AbstractEntity {

    private String nama;
    private String noHp;
    private String alamat;

    public Pelanggan() {
        this(0, "", "", "");
    }

    // Overloading: untuk data baru (belum punya id)
    public Pelanggan(String nama, String noHp, String alamat) {
        this(0, nama, noHp, alamat);
    }

    public Pelanggan(int id, String nama, String noHp, String alamat) {
        super(id);
        this.nama = nama;
        this.noHp = noHp;
        this.alamat = alamat;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    @Override
    public String getDisplayName() {
        return nama;
    }
}
