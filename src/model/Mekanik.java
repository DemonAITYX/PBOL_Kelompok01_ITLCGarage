package model;

/**
 * Entity mekanik bengkel.
 */
public class Mekanik extends AbstractEntity {

    private String nama;
    private String noHp;
    private String spesialisasi;

    public Mekanik() {
        this(0, "", "", "");
    }

    // Overloading: untuk data baru (belum punya id)
    public Mekanik(String nama, String noHp, String spesialisasi) {
        this(0, nama, noHp, spesialisasi);
    }

    public Mekanik(int id, String nama, String noHp, String spesialisasi) {
        super(id);
        this.nama = nama;
        this.noHp = noHp;
        this.spesialisasi = spesialisasi;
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

    public String getSpesialisasi() {
        return spesialisasi;
    }

    public void setSpesialisasi(String spesialisasi) {
        this.spesialisasi = spesialisasi;
    }

    @Override
    public String getDisplayName() {
        return nama;
    }
}
