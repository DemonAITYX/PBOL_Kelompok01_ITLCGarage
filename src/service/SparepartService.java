package service;

import dao.SparepartDAO;
import exception.BusinessException;
import model.Sparepart;
import util.Validasi;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Aturan bisnis sparepart: validasi data, deteksi stok menipis,
 * serta penambahan dan pengurangan stok (stok tidak boleh minus).
 */
public class SparepartService {

    /** Sparepart dianggap menipis jika stok kurang dari atau sama dengan nilai ini. */
    public static final int BATAS_STOK_MENIPIS = 5;

    private final SparepartDAO sparepartDAO;

    public SparepartService() {
        this(new SparepartDAO());
    }

    // Overloading: memudahkan pengujian dengan DAO pengganti
    public SparepartService(SparepartDAO sparepartDAO) {
        this.sparepartDAO = sparepartDAO;
    }

    public List<Sparepart> getAll() throws BusinessException {
        try {
            return sparepartDAO.findAll();
        } catch (SQLException e) {
            throw new BusinessException("Gagal memuat data sparepart.", e);
        }
    }

    /** Pencarian kode atau nama (tidak peka huruf besar/kecil); kata kunci kosong mengembalikan semua. */
    public List<Sparepart> cari(String kataKunci) throws BusinessException {
        List<Sparepart> semua = getAll();
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return semua;
        }
        String kata = kataKunci.trim().toLowerCase(Locale.ROOT);
        List<Sparepart> hasil = new ArrayList<>();
        for (Sparepart sp : semua) {
            if (sp.getKode().toLowerCase(Locale.ROOT).contains(kata) || sp.getNama().toLowerCase(Locale.ROOT).contains(kata)) {
                hasil.add(sp);
            }
        }
        return hasil;
    }

    public Sparepart getById(int id) throws BusinessException {
        try {
            Sparepart sp = sparepartDAO.findById(id);
            if (sp == null) {
                throw new BusinessException("Sparepart tidak ditemukan.");
            }
            return sp;
        } catch (SQLException e) {
            throw new BusinessException("Gagal memuat data sparepart.", e);
        }
    }

    public void tambah(Sparepart sp) throws BusinessException {
        validasi(sp);
        try {
            if (sparepartDAO.findByKode(sp.getKode()) != null) {
                throw new BusinessException("Kode sparepart '" + sp.getKode() + "' sudah dipakai.");
            }
            sparepartDAO.insert(sp);
        } catch (SQLException e) {
            throw new BusinessException("Gagal menyimpan sparepart.", e);
        }
    }

    public void ubah(Sparepart sp) throws BusinessException {
        validasi(sp);
        try {
            Sparepart sama = sparepartDAO.findByKode(sp.getKode());
            if (sama != null && sama.getId() != sp.getId()) {
                throw new BusinessException("Kode sparepart '" + sp.getKode() + "' sudah dipakai.");
            }
            if (!sparepartDAO.update(sp)) {
                throw new BusinessException("Sparepart tidak ditemukan.");
            }
        } catch (SQLException e) {
            throw new BusinessException("Gagal mengubah sparepart.", e);
        }
    }

    public void hapus(int id) throws BusinessException {
        try {
            if (!sparepartDAO.delete(id)) {
                throw new BusinessException("Sparepart tidak ditemukan.");
            }
        } catch (SQLException e) {
            // Biasanya karena sparepart sudah dipakai di detail servis (foreign key)
            throw new BusinessException("Gagal menghapus sparepart. Mungkin masih dipakai pada transaksi.", e);
        }
    }

    /** Menambah stok (restock). */
    public void tambahStok(int id, int jumlah) throws BusinessException {
        if (jumlah <= 0) {
            throw new BusinessException("Jumlah tambah stok harus lebih dari 0.");
        }
        ubahStok(id, jumlah);
    }

    /** Mengurangi stok (mis. dipakai transaksi). Ditolak jika stok tidak cukup. */
    public void kurangiStok(int id, int jumlah) throws BusinessException {
        if (jumlah <= 0) {
            throw new BusinessException("Jumlah pengurangan stok harus lebih dari 0.");
        }
        ubahStok(id, -jumlah);
    }

    /** @return daftar sparepart yang stoknya menipis (&lt;= BATAS_STOK_MENIPIS) */
    public List<Sparepart> getStokMenipis() throws BusinessException {
        try {
            return sparepartDAO.findStokDibawah(BATAS_STOK_MENIPIS);
        } catch (SQLException e) {
            throw new BusinessException("Gagal memuat data stok menipis.", e);
        }
    }

    public boolean isStokMenipis(Sparepart sp) {
        return sp.getStok() <= BATAS_STOK_MENIPIS;
    }

    private void ubahStok(int id, int delta) throws BusinessException {
        try {
            if (sparepartDAO.updateStok(id, delta)) {
                return;
            }
            // Update ditolak: bedakan antara id tidak ada dan stok tidak cukup
            Sparepart sp = sparepartDAO.findById(id);
            if (sp == null) {
                throw new BusinessException("Sparepart tidak ditemukan.");
            }
            throw new BusinessException("Stok " + sp.getNama() + " tidak cukup. Sisa stok: "
                    + sp.getStok() + ", diminta: " + (-delta) + ".");
        } catch (SQLException e) {
            throw new BusinessException("Gagal memperbarui stok.", e);
        }
    }

    private void validasi(Sparepart sp) throws BusinessException {
        if (sp == null) {
            throw new BusinessException("Data sparepart tidak boleh kosong.");
        }
        if (isBlank(sp.getKode())) {
            throw new BusinessException("Kode sparepart wajib diisi.");
        }
        if (isBlank(sp.getNama())) {
            throw new BusinessException("Nama sparepart wajib diisi.");
        }
        Validasi.angkaValid(sp.getHarga(), "Harga");
        if (sp.getHarga() < 0) {
            throw new BusinessException("Harga tidak boleh negatif.");
        }
        Validasi.maksimalKarakter(sp.getKode(), 30, "Kode sparepart");
        Validasi.maksimalKarakter(sp.getNama(), 100, "Nama sparepart");
        if (sp.getStok() < 0) {
            throw new BusinessException("Stok tidak boleh minus.");
        }
        sp.setKode(sp.getKode().trim());
        sp.setNama(sp.getNama().trim());
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
