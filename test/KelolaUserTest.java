import exception.BusinessException;
import model.User;
import service.AuthService;

/**
 * Pengujian aturan akses ADMIN dan KASIR untuk kelola user, tanpa database.
 * Jalankan seperti SkenarioTest (lihat docs/pengujian.md): java -cp out KelolaUserTest
 */
public class KelolaUserTest {

    private static int lulus;
    private static int gagal;

    public static void main(String[] args) throws Exception {
        FakeDao.Users dao = new FakeDao.Users();
        dao.data.add(new User(1, "admin", AuthService.hash("admin123"), "Administrator", User.ROLE_ADMIN));
        dao.data.add(new User(2, "kasir", AuthService.hash("kasir123"), "Kasir Bengkel", User.ROLE_KASIR));
        AuthService auth = new AuthService(dao);

        System.out.println("== Kelola User: KASIR ==");
        auth.login("kasir", "kasir123");
        tolak("U01 kasir tidak boleh melihat daftar user", "Hanya admin", () -> auth.getAllUsers());
        tolak("U02 kasir tidak boleh mengubah user", "Hanya admin",
                () -> auth.ubahUser(2, "Nama Baru", User.ROLE_ADMIN, ""));
        tolak("U03 kasir tidak boleh menghapus user", "Hanya admin", () -> auth.hapusUser(1));
        cek("U04 data tidak berubah setelah ditolak",
                dao.data.size() == 2 && dao.findById(2).getRole().equals(User.ROLE_KASIR));

        System.out.println("== Kelola User: ADMIN ==");
        auth.login("admin", "admin123");
        cek("U05 admin melihat 2 user", ambil(() -> auth.getAllUsers().size()) == 2);
        berhasil("U06 admin mengubah nama dan role kasir", () -> auth.ubahUser(2, "Kasir Utama", User.ROLE_ADMIN, ""));
        cek("U07 perubahan nama dan role tersimpan",
                dao.findById(2).getNamaLengkap().equals("Kasir Utama") && dao.findById(2).isAdmin());
        cek("U08 password kosong mempertahankan password lama",
                dao.findById(2).getPasswordHash().equals(AuthService.hash("kasir123")));
        berhasil("U09 admin mengganti password", () -> auth.ubahUser(2, "Kasir Utama", User.ROLE_KASIR, "sandibaru"));
        cek("U10 password baru tersimpan sebagai hash",
                dao.findById(2).getPasswordHash().equals(AuthService.hash("sandibaru")));
        tolak("U11 nama kosong ditolak", "Nama lengkap wajib", () -> auth.ubahUser(2, "  ", User.ROLE_KASIR, ""));
        tolak("U12 role tidak valid ditolak", "Role tidak valid", () -> auth.ubahUser(2, "Kasir", "BOS", ""));
        tolak("U13 password baru kurang 6 karakter", "minimal 6", () -> auth.ubahUser(2, "Kasir", User.ROLE_KASIR, "abc"));
        tolak("U14 admin tidak boleh menurunkan role sendiri", "tidak boleh diturunkan",
                () -> auth.ubahUser(1, "Administrator", User.ROLE_KASIR, ""));
        tolak("U15 ubah user yang tidak ada", "tidak ditemukan", () -> auth.ubahUser(99, "X", User.ROLE_KASIR, ""));
        tolak("U16 admin tidak boleh menghapus akun sendiri", "tidak boleh dihapus", () -> auth.hapusUser(1));
        tolak("U17 hapus user yang tidak ada", "tidak ditemukan", () -> auth.hapusUser(99));
        berhasil("U18 admin menghapus user lain", () -> auth.hapusUser(2));
        cek("U19 user terhapus dari data", dao.data.size() == 1 && dao.findById(2) == null);

        System.out.println();
        System.out.println("Hasil: " + lulus + " lulus, " + gagal + " gagal");
        System.exit(gagal == 0 ? 0 : 1);
    }

    @FunctionalInterface
    private interface Aksi {
        void jalankan() throws Exception;
    }

    @FunctionalInterface
    private interface Ambil<T> {
        T jalankan() throws Exception;
    }

    private static <T> T ambil(Ambil<T> a) {
        try {
            return a.jalankan();
        } catch (Exception e) {
            System.out.println("  [!] pengecualian tak terduga: " + e);
            return null;
        }
    }

    private static void berhasil(String nama, Aksi aksi) {
        try {
            aksi.jalankan();
            cek(nama, true);
        } catch (Exception e) {
            cek(nama + " (pengecualian: " + e.getMessage() + ")", false);
        }
    }

    private static void tolak(String nama, String potonganPesan, Aksi aksi) {
        try {
            aksi.jalankan();
            cek(nama + " (seharusnya ditolak)", false);
        } catch (BusinessException e) {
            boolean cocok = e.getMessage() != null && e.getMessage().contains(potonganPesan);
            cek(nama + " -> \"" + e.getMessage() + "\"", cocok);
        } catch (Exception e) {
            cek(nama + " (jenis pengecualian salah: " + e + ")", false);
        }
    }

    private static void cek(String nama, boolean kondisi) {
        if (kondisi) {
            lulus++;
            System.out.println("  [LULUS] " + nama);
        } else {
            gagal++;
            System.out.println("  [GAGAL] " + nama);
        }
    }
}
