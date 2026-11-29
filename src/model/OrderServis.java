package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity order servis motor: header order beserta daftar sparepart yang dipakai.
 * Status berjalan maju: BARU -> PROSES -> SELESAI.
 */
public class OrderServis extends AbstractEntity {

    public static final String STATUS_BARU = "BARU";
    public static final String STATUS_PROSES = "PROSES";
    public static final String STATUS_SELESAI = "SELESAI";

    private int idPelanggan;
    private int idKendaraan;
    private int idMekanik;
    private LocalDateTime tanggal;
    private String keluhan;
    private double biayaJasa;
    private double totalBiaya;
    private String status;
    private final List<DetailServis> details = new ArrayList<>();

    public OrderServis() {
        this(0, 0, 0, 0, LocalDateTime.now(), "", 0, 0, STATUS_BARU);
    }

    // Overloading: order baru (belum punya id, status BARU, tanggal sekarang)
    public OrderServis(int idPelanggan, int idKendaraan, int idMekanik, String keluhan, double biayaJasa) {
        this(0, idPelanggan, idKendaraan, idMekanik, LocalDateTime.now(), keluhan, biayaJasa, 0, STATUS_BARU);
    }

    public OrderServis(int id, int idPelanggan, int idKendaraan, int idMekanik, LocalDateTime tanggal,
                       String keluhan, double biayaJasa, double totalBiaya, String status) {
        super(id);
        this.idPelanggan = idPelanggan;
        this.idKendaraan = idKendaraan;
        this.idMekanik = idMekanik;
        this.tanggal = tanggal;
        this.keluhan = keluhan;
        this.biayaJasa = biayaJasa;
        this.totalBiaya = totalBiaya;
        this.status = status;
    }

    public int getIdPelanggan() {
        return idPelanggan;
    }

    public void setIdPelanggan(int idPelanggan) {
        this.idPelanggan = idPelanggan;
    }

    public int getIdKendaraan() {
        return idKendaraan;
    }

    public void setIdKendaraan(int idKendaraan) {
        this.idKendaraan = idKendaraan;
    }

    public int getIdMekanik() {
        return idMekanik;
    }

    public void setIdMekanik(int idMekanik) {
        this.idMekanik = idMekanik;
    }

    public LocalDateTime getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDateTime tanggal) {
        this.tanggal = tanggal;
    }

    public String getKeluhan() {
        return keluhan;
    }

    public void setKeluhan(String keluhan) {
        this.keluhan = keluhan;
    }

    public double getBiayaJasa() {
        return biayaJasa;
    }

    public void setBiayaJasa(double biayaJasa) {
        this.biayaJasa = biayaJasa;
    }

    public double getTotalBiaya() {
        return totalBiaya;
    }

    public void setTotalBiaya(double totalBiaya) {
        this.totalBiaya = totalBiaya;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    /** Salinan daftar agar list internal tidak bisa diubah dari luar. */
    public List<DetailServis> getDetails() {
        return new ArrayList<>(details);
    }

    public void setDetails(List<DetailServis> baru) {
        details.clear();
        if (baru != null) {
            details.addAll(baru);
        }
    }

    public void tambahDetail(DetailServis detail) {
        details.add(detail);
    }

    /** Total sparepart + biaya jasa, dihitung dari detail saat ini. */
    public double hitungTotal() {
        double total = biayaJasa;
        for (DetailServis d : details) {
            total += d.getSubtotal();
        }
        return total;
    }

    @Override
    public String getDisplayName() {
        return "Order #" + getId() + " (" + status + ")";
    }
}
