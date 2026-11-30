package service;

import dao.KendaraanDAO;
import exception.BusinessException;
import model.Kendaraan;
import util.Validasi;

import java.sql.SQLException;
import java.time.Year;
import java.util.List;
import java.util.Locale;

/**
 * Aturan bisnis kendaraan: validasi data, nomor polisi unik, dan operasi CRUD.
 */
public class KendaraanService {

    private static final int TAHUN_MINIMAL = 1980;

    private final KendaraanDAO kendaraanDAO;

    public KendaraanService() {
        this(new KendaraanDAO());
    }

    // Overloading: memudahkan pengujian dengan DAO pengganti
    public KendaraanService(KendaraanDAO kendaraanDAO) {
        this.kendaraanDAO = kendaraanDAO;
    }

    public List<Kendaraan> getAll() throws BusinessException {
        try {
            return kendaraanDAO.findAll();
        } catch (SQLException e) {
            throw new BusinessException("Gagal memuat data kendaraan.", e);
        }
    }

    public List<Kendaraan> getByPelanggan(int idPelanggan) throws BusinessException {
        try {
            return kendaraanDAO.findByPelanggan(idPelanggan);
        } catch (SQLException e) {
            throw new BusinessException("Gagal memuat kendaraan pelanggan.", e);
        }
    }

    public Kendaraan getById(int id) throws BusinessException {
        try {
            Kendaraan k = kendaraanDAO.findById(id);
            if (k == null) {
                throw new BusinessException("Kendaraan tidak ditemukan.");
            }
            return k;
        } catch (SQLException e) {
            throw new BusinessException("Gagal memuat data kendaraan.", e);
        }
    }

    public void tambah(Kendaraan k) throws BusinessException {
        validasi(k);
        try {
            if (kendaraanDAO.findByNoPolisi(k.getNoPolisi()) != null) {
                throw new BusinessException("Nomor polisi '" + k.getNoPolisi() + "' sudah terdaftar.");
            }
            kendaraanDAO.insert(k);
        } catch (SQLException e) {
            throw new BusinessException("Gagal menyimpan kendaraan. Pastikan pelanggan masih ada.", e);
        }
    }

    public void ubah(Kendaraan k) throws BusinessException {
        validasi(k);
        try {
            Kendaraan sama = kendaraanDAO.findByNoPolisi(k.getNoPolisi());
            if (sama != null && sama.getId() != k.getId()) {
                throw new BusinessException("Nomor polisi '" + k.getNoPolisi() + "' sudah terdaftar.");
            }
            if (!kendaraanDAO.update(k)) {
                throw new BusinessException("Kendaraan tidak ditemukan.");
            }
        } catch (SQLException e) {
            throw new BusinessException("Gagal mengubah kendaraan.", e);
        }
    }

    public void hapus(int id) throws BusinessException {
        try {
            if (!kendaraanDAO.delete(id)) {
                throw new BusinessException("Kendaraan tidak ditemukan.");
            }
        } catch (SQLException e) {
            // Biasanya karena kendaraan sudah tercatat pada order servis (foreign key)
            throw new BusinessException("Gagal menghapus kendaraan. Mungkin masih dipakai pada order servis.", e);
        }
    }

    private void validasi(Kendaraan k) throws BusinessException {
        if (k == null) {
            throw new BusinessException("Data kendaraan tidak boleh kosong.");
        }
        if (k.getIdPelanggan() <= 0) {
            throw new BusinessException("Pemilik (pelanggan) wajib dipilih.");
        }
        if (k.getNoPolisi() == null || k.getNoPolisi().trim().isEmpty()) {
            throw new BusinessException("Nomor polisi wajib diisi.");
        }
        if (k.getMerk() == null || k.getMerk().trim().isEmpty()) {
            throw new BusinessException("Merk kendaraan wajib diisi.");
        }
        int tahunIni = Year.now().getValue();
        if (k.getTahun() != 0 && (k.getTahun() < TAHUN_MINIMAL || k.getTahun() > tahunIni)) {
            throw new BusinessException("Tahun harus antara " + TAHUN_MINIMAL + " dan " + tahunIni + ".");
        }
        // Nomor polisi disimpan huruf besar dengan spasi tunggal agar pencarian konsisten
        k.setNoPolisi(k.getNoPolisi().trim().replaceAll("\\s+", " ").toUpperCase(Locale.ROOT));
        Validasi.maksimalKarakter(k.getNoPolisi(), 15, "Nomor polisi");
        Validasi.maksimalKarakter(k.getMerk(), 50, "Merk kendaraan");
        Validasi.maksimalKarakter(k.getTipe(), 50, "Tipe kendaraan");
        k.setMerk(k.getMerk().trim());
        k.setTipe(k.getTipe() == null ? "" : k.getTipe().trim());
    }
}
