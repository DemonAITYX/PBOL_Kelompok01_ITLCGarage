package model;

/**
 * Rekap pendapatan satu mekanik: jumlah order yang ditangani dan total biayanya.
 * Hanya untuk dibaca (tanpa setter).
 */
public class RekapMekanik {

    private final int idMekanik;
    private final String namaMekanik;
    private final int jumlahOrder;
    private final double totalPendapatan;

    public RekapMekanik(int idMekanik, String namaMekanik, int jumlahOrder, double totalPendapatan) {
        this.idMekanik = idMekanik;
        this.namaMekanik = namaMekanik;
        this.jumlahOrder = jumlahOrder;
        this.totalPendapatan = totalPendapatan;
    }

    public int getIdMekanik() {
        return idMekanik;
    }

    public String getNamaMekanik() {
        return namaMekanik;
    }

    public int getJumlahOrder() {
        return jumlahOrder;
    }

    public double getTotalPendapatan() {
        return totalPendapatan;
    }
}
