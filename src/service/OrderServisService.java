package service;

import dao.OrderServisDAO;
import exception.BusinessException;
import model.DetailServis;
import model.Kendaraan;
import model.OrderServis;
import model.Sparepart;
import util.Validasi;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Aturan bisnis transaksi servis: validasi order, kalkulasi biaya,
 * pengecekan stok, dan alur status. Penyimpanan + potong stok dilakukan
 * atomik oleh OrderServisDAO.
 */
public class OrderServisService {

    private final OrderServisDAO orderDAO;
    private final SparepartService sparepartService;
    private final KendaraanService kendaraanService;

    public OrderServisService() {
        this(new OrderServisDAO(), new SparepartService(), new KendaraanService());
    }

    // Overloading: memudahkan pengujian dengan dependensi pengganti
    public OrderServisService(OrderServisDAO orderDAO, SparepartService sparepartService,
                              KendaraanService kendaraanService) {
        this.orderDAO = orderDAO;
        this.sparepartService = sparepartService;
        this.kendaraanService = kendaraanService;
    }

    /**
     * Membuat order servis baru. Harga sparepart selalu diambil dari database
     * (bukan dari input) dan baris dengan sparepart sama digabung jumlahnya.
     *
     * @param permintaan sparepart yang dipakai; hanya idSparepart dan jumlah yang dibaca
     * @return order tersimpan lengkap dengan id, detail, dan total biaya
     */
    public OrderServis buatOrder(int idPelanggan, int idKendaraan, int idMekanik,
                                 String keluhan, double biayaJasa,
                                 List<DetailServis> permintaan) throws BusinessException {
        if (idPelanggan <= 0) {
            throw new BusinessException("Pelanggan wajib dipilih.");
        }
        if (idKendaraan <= 0) {
            throw new BusinessException("Kendaraan wajib dipilih.");
        }
        if (idMekanik <= 0) {
            throw new BusinessException("Mekanik wajib dipilih.");
        }
        if (keluhan == null || keluhan.trim().isEmpty()) {
            throw new BusinessException("Keluhan wajib diisi.");
        }
        Validasi.angkaValid(biayaJasa, "Biaya jasa");
        if (biayaJasa < 0) {
            throw new BusinessException("Biaya jasa tidak boleh negatif.");
        }
        Validasi.maksimalKarakter(keluhan, 255, "Keluhan");
        Kendaraan kendaraan = kendaraanService.getById(idKendaraan);
        if (kendaraan.getIdPelanggan() != idPelanggan) {
            throw new BusinessException(
                    "Kendaraan " + kendaraan.getNoPolisi() + " bukan milik pelanggan yang dipilih.");
        }
        List<DetailServis> detail = siapkanDetail(permintaan);
        if (detail.isEmpty() && biayaJasa == 0) {
            throw new BusinessException("Order harus memiliki biaya jasa atau minimal satu sparepart.");
        }

        OrderServis order = new OrderServis(idPelanggan, idKendaraan, idMekanik, keluhan.trim(), biayaJasa);
        order.setTanggal(LocalDateTime.now());
        order.setDetails(detail);
        order.setTotalBiaya(order.hitungTotal());

        try {
            orderDAO.insert(order);
            return order;
        } catch (SQLException e) {
            // SQLState 23xxx = pelanggaran foreign key/constraint, mis. data induk sudah dihapus
            if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
                throw new BusinessException(
                        "Data pelanggan, kendaraan, atau mekanik tidak ditemukan. Muat ulang layar lalu coba lagi.", e);
            }
            throw new BusinessException(
                    "Gagal menyimpan order servis. Stok sparepart mungkin berubah, silakan coba lagi.", e);
        }
    }

    /** Pratinjau total tanpa menyimpan, untuk ditampilkan di form. */
    public double hitungTotal(double biayaJasa, List<DetailServis> detail) throws BusinessException {
        Validasi.angkaValid(biayaJasa, "Biaya jasa");
        if (biayaJasa < 0) {
            throw new BusinessException("Biaya jasa tidak boleh negatif.");
        }
        double total = biayaJasa;
        if (detail != null) {
            for (DetailServis d : detail) {
                total += d.getSubtotal();
            }
        }
        return total;
    }

    public List<OrderServis> getAll() throws BusinessException {
        try {
            return orderDAO.findAll();
        } catch (SQLException e) {
            throw new BusinessException("Gagal memuat data order servis.", e);
        }
    }

    public List<OrderServis> getByStatus(String status) throws BusinessException {
        if (!statusValid(status)) {
            throw new BusinessException("Status tidak valid.");
        }
        try {
            return orderDAO.findByStatus(status);
        } catch (SQLException e) {
            throw new BusinessException("Gagal memuat data order servis.", e);
        }
    }

    public OrderServis getById(int id) throws BusinessException {
        try {
            OrderServis order = orderDAO.findById(id);
            if (order == null) {
                throw new BusinessException("Order servis tidak ditemukan.");
            }
            return order;
        } catch (SQLException e) {
            throw new BusinessException("Gagal memuat order servis.", e);
        }
    }

    /** Mengubah status; hanya boleh maju satu tahap: BARU -> PROSES -> SELESAI. */
    public void ubahStatus(int id, String statusBaru) throws BusinessException {
        if (!statusValid(statusBaru)) {
            throw new BusinessException("Status tidak valid.");
        }
        OrderServis order = getById(id);
        if (!urutanBerikutnya(order.getStatus()).equals(statusBaru)) {
            throw new BusinessException("Status tidak dapat diubah dari " + order.getStatus()
                    + " ke " + statusBaru + ".");
        }
        try {
            if (!orderDAO.updateStatus(id, order.getStatus(), statusBaru)) {
                throw new BusinessException("Status order #" + id
                        + " sudah diubah pengguna lain. Muat ulang layar lalu coba lagi.");
            }
        } catch (SQLException e) {
            throw new BusinessException("Gagal mengubah status order.", e);
        }
    }

    /**
     * Pilihan untuk dropdown status: status order saat ini (pilihan pertama) dan tahap berikutnya.
     * Order SELESAI hanya punya satu pilihan karena status tidak dapat dimundurkan atau dilompati.
     */
    public List<String> getStatusTersedia(String statusSekarang) {
        List<String> hasil = new ArrayList<>();
        hasil.add(statusSekarang);
        String berikutnya = urutanBerikutnya(statusSekarang);
        if (!berikutnya.isEmpty()) {
            hasil.add(berikutnya);
        }
        return hasil;
    }

    /**
     * Memajukan status satu tahap (BARU -> PROSES -> SELESAI).
     *
     * @return status baru
     */
    public String lanjutkanStatus(int id) throws BusinessException {
        OrderServis order = getById(id);
        String berikutnya = urutanBerikutnya(order.getStatus());
        if (berikutnya.isEmpty()) {
            throw new BusinessException("Order #" + id + " sudah selesai.");
        }
        ubahStatus(id, berikutnya);
        return berikutnya;
    }

    /** Memvalidasi tiap baris, mengisi harga dan nama dari database, dan menggabung baris duplikat. */
    private List<DetailServis> siapkanDetail(List<DetailServis> permintaan) throws BusinessException {
        Map<Integer, DetailServis> hasil = new LinkedHashMap<>();
        if (permintaan != null) {
            for (DetailServis req : permintaan) {
                if (req.getJumlah() <= 0) {
                    throw new BusinessException("Jumlah sparepart harus lebih dari 0.");
                }
                DetailServis ada = hasil.get(req.getIdSparepart());
                if (ada != null) {
                    ada.setJumlah(ada.getJumlah() + req.getJumlah());
                } else {
                    Sparepart sp = sparepartService.getById(req.getIdSparepart());
                    hasil.put(sp.getId(),
                            new DetailServis(sp.getId(), sp.getNama(), req.getJumlah(), sp.getHarga()));
                }
            }
        }
        // Cek stok setelah digabung, sebelum menyentuh database transaksi
        for (DetailServis d : hasil.values()) {
            Sparepart sp = sparepartService.getById(d.getIdSparepart());
            if (sp.getStok() < d.getJumlah()) {
                throw new BusinessException("Stok " + sp.getNama() + " tidak cukup. Sisa stok: "
                        + sp.getStok() + ", diminta: " + d.getJumlah() + ".");
            }
        }
        return new ArrayList<>(hasil.values());
    }

    private boolean statusValid(String status) {
        return OrderServis.STATUS_BARU.equals(status)
                || OrderServis.STATUS_PROSES.equals(status)
                || OrderServis.STATUS_SELESAI.equals(status);
    }

    private String urutanBerikutnya(String statusSekarang) {
        if (OrderServis.STATUS_BARU.equals(statusSekarang)) {
            return OrderServis.STATUS_PROSES;
        }
        if (OrderServis.STATUS_PROSES.equals(statusSekarang)) {
            return OrderServis.STATUS_SELESAI;
        }
        return "";
    }
}
