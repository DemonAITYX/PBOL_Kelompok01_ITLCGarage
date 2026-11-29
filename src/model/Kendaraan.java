package model;

/**
 * Entity kendaraan (motor) milik seorang pelanggan.
 */
public class Kendaraan extends AbstractEntity {

    private int idPelanggan;
    private String namaPelanggan; // hanya untuk tampilan, diisi lewat JOIN
    private String noPolisi;
    private String merk;
    private String tipe;
    private int tahun;

    public Kendaraan() {
        this(0, 0, "", "", "", "", 0);
    }

    // Overloading: untuk data baru (belum punya id)
    public Kendaraan(int idPelanggan, String noPolisi, String merk, String tipe, int tahun) {
        this(0, idPelanggan, "", noPolisi, merk, tipe, tahun);
    }

    public Kendaraan(int id, int idPelanggan, String namaPelanggan, String noPolisi,
                     String merk, String tipe, int tahun) {
        super(id);
        this.idPelanggan = idPelanggan;
        this.namaPelanggan = namaPelanggan;
        this.noPolisi = noPolisi;
        this.merk = merk;
        this.tipe = tipe;
        this.tahun = tahun;
    }

    public int getIdPelanggan() {
        return idPelanggan;
    }

    public void setIdPelanggan(int idPelanggan) {
        this.idPelanggan = idPelanggan;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public void setNamaPelanggan(String namaPelanggan) {
        this.namaPelanggan = namaPelanggan;
    }

    public String getNoPolisi() {
        return noPolisi;
    }

    public void setNoPolisi(String noPolisi) {
        this.noPolisi = noPolisi;
    }

    public String getMerk() {
        return merk;
    }

    public void setMerk(String merk) {
        this.merk = merk;
    }

    public String getTipe() {
        return tipe;
    }

    public void setTipe(String tipe) {
        this.tipe = tipe;
    }

    public int getTahun() {
        return tahun;
    }

    public void setTahun(int tahun) {
        this.tahun = tahun;
    }

    @Override
    public String getDisplayName() {
        return noPolisi + " - " + merk + (tipe == null || tipe.isEmpty() ? "" : " " + tipe);
    }
}
