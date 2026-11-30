import dao.KendaraanDAO;
import dao.OrderServisDAO;
import dao.PelangganDAO;
import dao.SparepartDAO;
import dao.UserDAO;
import model.DetailServis;
import model.Kendaraan;
import model.OrderServis;
import model.Pelanggan;
import model.Sparepart;
import model.User;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pengganti berbasis memori untuk pengujian service tanpa database.
 * Tiap DAO menimpa method DAO asli, jadi tidak ada koneksi JDBC yang dibuka.
 */
public final class FakeDao {

    private FakeDao() {
    }

    public static class Users extends UserDAO {
        public final List<User> data = new ArrayList<>();
        private int seq = 1;

        @Override
        public void insert(User u) {
            u.setId(seq++);
            data.add(u);
        }

        @Override
        public User findByUsername(String username) {
            for (User u : data) {
                if (u.getUsername().equals(username)) {
                    return u;
                }
            }
            return null;
        }

        @Override
        public List<User> findAll() {
            return new ArrayList<>(data);
        }

        @Override
        public User findById(int id) {
            for (User u : data) {
                if (u.getId() == id) {
                    return u;
                }
            }
            return null;
        }

        @Override
        public boolean update(User user) {
            return findById(user.getId()) != null;
        }

        @Override
        public boolean delete(int id) {
            return data.removeIf(u -> u.getId() == id);
        }
    }

    public static class Pelanggans extends PelangganDAO {
        public final List<Pelanggan> data = new ArrayList<>();
        private int seq = 1;
        public boolean gagalHapus;

        @Override
        public void insert(Pelanggan p) {
            p.setId(seq++);
            data.add(p);
        }

        @Override
        public boolean update(Pelanggan p) {
            for (int i = 0; i < data.size(); i++) {
                if (data.get(i).getId() == p.getId()) {
                    data.set(i, p);
                    return true;
                }
            }
            return false;
        }

        @Override
        public boolean delete(int id) throws SQLException {
            if (gagalHapus) {
                throw new SQLException("FK constraint");
            }
            return data.removeIf(p -> p.getId() == id);
        }

        @Override
        public Pelanggan findById(int id) {
            for (Pelanggan p : data) {
                if (p.getId() == id) {
                    return p;
                }
            }
            return null;
        }

        @Override
        public List<Pelanggan> findAll() {
            return new ArrayList<>(data);
        }

        @Override
        public List<Pelanggan> cariByNama(String kata) {
            List<Pelanggan> hasil = new ArrayList<>();
            for (Pelanggan p : data) {
                if (p.getNama().toLowerCase().contains(kata.toLowerCase())) {
                    hasil.add(p);
                }
            }
            return hasil;
        }
    }

    public static class Kendaraans extends KendaraanDAO {
        public final List<Kendaraan> data = new ArrayList<>();
        private int seq = 1;

        @Override
        public void insert(Kendaraan k) {
            k.setId(seq++);
            data.add(k);
        }

        @Override
        public boolean update(Kendaraan k) {
            for (int i = 0; i < data.size(); i++) {
                if (data.get(i).getId() == k.getId()) {
                    data.set(i, k);
                    return true;
                }
            }
            return false;
        }

        @Override
        public boolean delete(int id) {
            return data.removeIf(k -> k.getId() == id);
        }

        @Override
        public Kendaraan findById(int id) {
            for (Kendaraan k : data) {
                if (k.getId() == id) {
                    return k;
                }
            }
            return null;
        }

        @Override
        public List<Kendaraan> findAll() {
            return new ArrayList<>(data);
        }

        @Override
        public Kendaraan findByNoPolisi(String noPolisi) {
            for (Kendaraan k : data) {
                if (k.getNoPolisi().equals(noPolisi)) {
                    return k;
                }
            }
            return null;
        }
    }

    public static class Spareparts extends SparepartDAO {
        public final List<Sparepart> data = new ArrayList<>();

        public Sparepart tambah(int id, String kode, String nama, double harga, int stok) {
            Sparepart sp = new Sparepart(id, kode, nama, harga, stok);
            data.add(sp);
            return sp;
        }

        @Override
        public Sparepart findById(int id) {
            for (Sparepart sp : data) {
                if (sp.getId() == id) {
                    return sp;
                }
            }
            return null;
        }

        @Override
        public boolean updateStok(int id, int delta) {
            Sparepart sp = findById(id);
            if (sp == null || sp.getStok() + delta < 0) {
                return false;
            }
            sp.setStok(sp.getStok() + delta);
            return true;
        }

        @Override
        public List<Sparepart> findStokDibawah(int batas) {
            List<Sparepart> hasil = new ArrayList<>();
            for (Sparepart sp : data) {
                if (sp.getStok() <= batas) {
                    hasil.add(sp);
                }
            }
            return hasil;
        }
    }

    /** Meniru perilaku atomik DAO asli: stok dipotong hanya jika semua detail cukup. */
    public static class Orders extends OrderServisDAO {
        public final List<OrderServis> data = new ArrayList<>();
        private final Spareparts spareparts;
        private int seq = 1;

        public Orders(Spareparts spareparts) {
            this.spareparts = spareparts;
        }

        @Override
        public void insert(OrderServis order) throws SQLException {
            for (DetailServis d : order.getDetails()) {
                Sparepart sp = spareparts.findById(d.getIdSparepart());
                if (sp == null || sp.getStok() < d.getJumlah()) {
                    throw new SQLException("Stok tidak cukup");
                }
            }
            for (DetailServis d : order.getDetails()) {
                spareparts.updateStok(d.getIdSparepart(), -d.getJumlah());
            }
            order.setId(seq++);
            data.add(order);
        }

        @Override
        public OrderServis findById(int id) {
            for (OrderServis o : data) {
                if (o.getId() == id) {
                    return o;
                }
            }
            return null;
        }

        @Override
        public boolean updateStatus(int id, String statusLama, String statusBaru) {
            OrderServis o = findById(id);
            if (o == null || !o.getStatus().equals(statusLama)) {
                return false;
            }
            o.setStatus(statusBaru);
            return true;
        }

        @Override
        public List<OrderServis> findAll() {
            return new ArrayList<>(data);
        }

        @Override
        public List<OrderServis> findByStatus(String status) {
            List<OrderServis> hasil = new ArrayList<>();
            for (OrderServis o : data) {
                if (o.getStatus().equals(status)) {
                    hasil.add(o);
                }
            }
            return hasil;
        }
    }
}
