package model;

/**
 * Satu baris sparepart yang dipakai dalam sebuah order servis.
 * Harga satuan disalin saat transaksi agar riwayat tidak berubah jika harga master berubah.
 */
public class DetailServis extends AbstractEntity {

    private int idOrder;
    private int idSparepart;
    private String namaSparepart;
    private int jumlah;
    private double hargaSatuan;

    public DetailServis() {
        this(0, 0, 0, "", 0, 0);
    }

    // Overloading: baris baru yang belum terikat ke order
    public DetailServis(int idSparepart, String namaSparepart, int jumlah, double hargaSatuan) {
        this(0, 0, idSparepart, namaSparepart, jumlah, hargaSatuan);
    }

    public DetailServis(int id, int idOrder, int idSparepart, String namaSparepart,
                        int jumlah, double hargaSatuan) {
        super(id);
        this.idOrder = idOrder;
        this.idSparepart = idSparepart;
        this.namaSparepart = namaSparepart;
        this.jumlah = jumlah;
        this.hargaSatuan = hargaSatuan;
    }

    public int getIdOrder() {
        return idOrder;
    }

    public void setIdOrder(int idOrder) {
        this.idOrder = idOrder;
    }

    public int getIdSparepart() {
        return idSparepart;
    }

    public void setIdSparepart(int idSparepart) {
        this.idSparepart = idSparepart;
    }

    public String getNamaSparepart() {
        return namaSparepart;
    }

    public void setNamaSparepart(String namaSparepart) {
        this.namaSparepart = namaSparepart;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }

    public double getHargaSatuan() {
        return hargaSatuan;
    }

    public void setHargaSatuan(double hargaSatuan) {
        this.hargaSatuan = hargaSatuan;
    }

    /** Dihitung, bukan disimpan: jumlah x harga satuan. */
    public double getSubtotal() {
        return jumlah * hargaSatuan;
    }

    @Override
    public String getDisplayName() {
        return namaSparepart + " x" + jumlah;
    }
}
