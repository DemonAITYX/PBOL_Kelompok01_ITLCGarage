package service;

import dao.PelangganDAO;
import exception.BusinessException;
import model.Pelanggan;
import util.Validasi;

import java.sql.SQLException;
import java.util.List;

/**
 * Aturan bisnis pelanggan: validasi data dan operasi CRUD.
 */
public class PelangganService {

    private final PelangganDAO pelangganDAO;

    public PelangganService() {
        this(new PelangganDAO());
    }

    // Overloading: memudahkan pengujian dengan DAO pengganti
    public PelangganService(PelangganDAO pelangganDAO) {
        this.pelangganDAO = pelangganDAO;
    }

    public List<Pelanggan> getAll() throws BusinessException {
        try {
            return pelangganDAO.findAll();
        } catch (SQLException e) {
            throw new BusinessException("Gagal memuat data pelanggan.", e);
        }
    }

    public Pelanggan getById(int id) throws BusinessException {
        try {
            Pelanggan p = pelangganDAO.findById(id);
            if (p == null) {
                throw new BusinessException("Pelanggan tidak ditemukan.");
            }
            return p;
        } catch (SQLException e) {
            throw new BusinessException("Gagal memuat data pelanggan.", e);
        }
    }

    /** Pencarian nama; kata kunci kosong mengembalikan semua pelanggan. */
    public List<Pelanggan> cari(String kataKunci) throws BusinessException {
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return getAll();
        }
        try {
            return pelangganDAO.cariByNama(kataKunci.trim());
        } catch (SQLException e) {
            throw new BusinessException("Gagal mencari pelanggan.", e);
        }
    }

    public void tambah(Pelanggan p) throws BusinessException {
        validasi(p);
        try {
            pelangganDAO.insert(p);
        } catch (SQLException e) {
            throw new BusinessException("Gagal menyimpan pelanggan.", e);
        }
    }

    public void ubah(Pelanggan p) throws BusinessException {
        validasi(p);
        try {
            if (!pelangganDAO.update(p)) {
                throw new BusinessException("Pelanggan tidak ditemukan.");
            }
        } catch (SQLException e) {
            throw new BusinessException("Gagal mengubah pelanggan.", e);
        }
    }

    public void hapus(int id) throws BusinessException {
        try {
            if (!pelangganDAO.delete(id)) {
                throw new BusinessException("Pelanggan tidak ditemukan.");
            }
        } catch (SQLException e) {
            // Biasanya karena pelanggan masih punya kendaraan atau order (foreign key)
            throw new BusinessException(
                    "Gagal menghapus pelanggan. Hapus kendaraannya dahulu dan pastikan tidak ada order.", e);
        }
    }

    private void validasi(Pelanggan p) throws BusinessException {
        if (p == null) {
            throw new BusinessException("Data pelanggan tidak boleh kosong.");
        }
        if (p.getNama() == null || p.getNama().trim().isEmpty()) {
            throw new BusinessException("Nama pelanggan wajib diisi.");
        }
        String hp = p.getNoHp() == null ? "" : p.getNoHp().trim();
        if (!hp.isEmpty() && !hp.matches("\\d{8,15}")) {
            throw new BusinessException("No. HP harus berupa angka 8-15 digit.");
        }
        Validasi.maksimalKarakter(p.getNama(), 100, "Nama pelanggan");
        Validasi.maksimalKarakter(p.getAlamat(), 255, "Alamat");
        p.setNama(p.getNama().trim());
        p.setNoHp(hp);
        p.setAlamat(p.getAlamat() == null ? "" : p.getAlamat().trim());
    }
}
