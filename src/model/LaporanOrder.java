package model;

import java.time.LocalDateTime;

/**
 * Satu baris laporan order servis, sudah memuat nama pelanggan, nomor polisi,
 * dan nama mekanik hasil JOIN. Hanya untuk dibaca (tanpa setter).
 */
public class LaporanOrder {

    private final int idOrder;
    private final LocalDateTime tanggal;
    private final String namaPelanggan;
    private final String noPolisi;
    private final String namaMekanik;
    private final String keluhan;
    private final double biayaJasa;
    private final double totalBiaya;
    private final String status;

    public LaporanOrder(int idOrder, LocalDateTime tanggal, String namaPelanggan, String noPolisi,
                        String namaMekanik, String keluhan, double biayaJasa, double totalBiaya,
                        String status) {
        this.idOrder = idOrder;
        this.tanggal = tanggal;
        this.namaPelanggan = namaPelanggan;
        this.noPolisi = noPolisi;
        this.namaMekanik = namaMekanik;
        this.keluhan = keluhan;
        this.biayaJasa = biayaJasa;
        this.totalBiaya = totalBiaya;
        this.status = status;
    }

    public int getIdOrder() {
        return idOrder;
    }

    public LocalDateTime getTanggal() {
        return tanggal;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public String getNoPolisi() {
        return noPolisi;
    }

    public String getNamaMekanik() {
        return namaMekanik;
    }

    public String getKeluhan() {
        return keluhan;
    }

    public double getBiayaJasa() {
        return biayaJasa;
    }

    public double getTotalBiaya() {
        return totalBiaya;
    }

    public String getStatus() {
        return status;
    }
}
