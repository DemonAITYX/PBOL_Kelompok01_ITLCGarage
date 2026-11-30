package service;

import dao.MekanikDAO;
import exception.BusinessException;
import model.Mekanik;
import util.Validasi;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Aturan bisnis mekanik: validasi data dan operasi CRUD.
 */
public class MekanikService {

    private final MekanikDAO mekanikDAO;

    public MekanikService() {
        this(new MekanikDAO());
    }

    // Overloading: memudahkan pengujian dengan DAO pengganti
    public MekanikService(MekanikDAO mekanikDAO) {
        this.mekanikDAO = mekanikDAO;
    }

    public List<Mekanik> getAll() throws BusinessException {
        try {
            return mekanikDAO.findAll();
        } catch (SQLException e) {
            throw new BusinessException("Gagal memuat data mekanik.", e);
        }
    }

    /** Pencarian nama (tidak peka huruf besar/kecil); kata kunci kosong mengembalikan semua. */
    public List<Mekanik> cari(String kataKunci) throws BusinessException {
        List<Mekanik> semua = getAll();
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return semua;
        }
        String kata = kataKunci.trim().toLowerCase(Locale.ROOT);
        List<Mekanik> hasil = new ArrayList<>();
        for (Mekanik m : semua) {
            if (m.getNama().toLowerCase(Locale.ROOT).contains(kata)) {
                hasil.add(m);
            }
        }
        return hasil;
    }

    public Mekanik getById(int id) throws BusinessException {
        try {
            Mekanik m = mekanikDAO.findById(id);
            if (m == null) {
                throw new BusinessException("Mekanik tidak ditemukan.");
            }
            return m;
        } catch (SQLException e) {
            throw new BusinessException("Gagal memuat data mekanik.", e);
        }
    }

    public void tambah(Mekanik m) throws BusinessException {
        validasi(m);
        try {
            mekanikDAO.insert(m);
        } catch (SQLException e) {
            throw new BusinessException("Gagal menyimpan mekanik.", e);
        }
    }

    public void ubah(Mekanik m) throws BusinessException {
        validasi(m);
        try {
            if (!mekanikDAO.update(m)) {
                throw new BusinessException("Mekanik tidak ditemukan.");
            }
        } catch (SQLException e) {
            throw new BusinessException("Gagal mengubah mekanik.", e);
        }
    }

    public void hapus(int id) throws BusinessException {
        try {
            if (!mekanikDAO.delete(id)) {
                throw new BusinessException("Mekanik tidak ditemukan.");
            }
        } catch (SQLException e) {
            // Biasanya karena mekanik sudah tercatat pada order servis (foreign key)
            throw new BusinessException("Gagal menghapus mekanik. Mungkin masih dipakai pada transaksi.", e);
        }
    }

    private void validasi(Mekanik m) throws BusinessException {
        if (m == null) {
            throw new BusinessException("Data mekanik tidak boleh kosong.");
        }
        if (m.getNama() == null || m.getNama().trim().isEmpty()) {
            throw new BusinessException("Nama mekanik wajib diisi.");
        }
        String hp = m.getNoHp() == null ? "" : m.getNoHp().trim();
        if (!hp.isEmpty() && !hp.matches("\\d{8,15}")) {
            throw new BusinessException("No. HP harus berupa angka 8-15 digit.");
        }
        Validasi.maksimalKarakter(m.getNama(), 100, "Nama mekanik");
        Validasi.maksimalKarakter(m.getSpesialisasi(), 100, "Spesialisasi");
        m.setNama(m.getNama().trim());
        m.setNoHp(hp);
        m.setSpesialisasi(m.getSpesialisasi() == null ? "" : m.getSpesialisasi().trim());
    }
}
