package view;

import model.User;
import service.AuthService;
import util.UIStyle;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Jendela utama. Dua tingkat CardLayout: kartu "login" dan kartu "aplikasi"
 * (sidebar + konten). Halaman konten dibuat ulang setiap dibuka agar datanya selalu segar.
 */
public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final String KARTU_LOGIN = "login";
    private static final String KARTU_APLIKASI = "aplikasi";

    public static final String HALAMAN_BERANDA = "Beranda";
    public static final String HALAMAN_PELANGGAN = "Pelanggan";
    public static final String HALAMAN_KENDARAAN = "Kendaraan";
    public static final String HALAMAN_SPAREPART = "Sparepart";
    public static final String HALAMAN_MEKANIK = "Mekanik";
    public static final String HALAMAN_ORDER = "Order Servis";
    public static final String HALAMAN_RIWAYAT = "Laporan & Riwayat";
    public static final String HALAMAN_USER = "Kelola User";

    /** Halaman yang hanya boleh dibuka ADMIN. */
    private static final Set<String> HALAMAN_ADMIN =
            Set.of(HALAMAN_SPAREPART, HALAMAN_MEKANIK, HALAMAN_USER);

    private final transient AuthService authService = new AuthService();
    private final CardLayout rootLayout = new CardLayout();
    private final JPanel root = new JPanel(rootLayout);
    private final CardLayout kontenLayout = new CardLayout();
    private final JPanel konten = new JPanel(kontenLayout);
    private final JLabel lblUser = new JLabel(" ");
    private final LoginPanel loginPanel;
    private final transient Map<String, Supplier<JPanel>> halaman = new LinkedHashMap<>();
    private final Map<String, JButton> tombolNav = new LinkedHashMap<>();
    private final Map<String, Component> jarakNav = new LinkedHashMap<>();
    private String halamanAktif;
    private JMenuBar menuBar;

    public MainFrame() {
        super("ITLC Garage - Manajemen Bengkel Servis Motor");
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                keluar();
            }
        });

        daftarkanHalaman();
        loginPanel = new LoginPanel(authService, this::setelahLogin);
        root.add(loginPanel, KARTU_LOGIN);
        root.add(buatLayarAplikasi(), KARTU_APLIKASI);
        menuBar = buatMenuBar();
        setContentPane(root);

        setMinimumSize(new Dimension(900, 620));
        setSize(1100, 700);
        setLocationRelativeTo(null);
        tampilkanLogin();
    }

    private void daftarkanHalaman() {
        halaman.put(HALAMAN_BERANDA, DashboardPanel::new);
        halaman.put(HALAMAN_PELANGGAN, PelangganPanel::new);
        halaman.put(HALAMAN_KENDARAAN, KendaraanPanel::new);
        halaman.put(HALAMAN_SPAREPART, SparepartPanel::new);
        halaman.put(HALAMAN_MEKANIK, MekanikPanel::new);
        halaman.put(HALAMAN_ORDER, TransaksiPanel::new);
        halaman.put(HALAMAN_RIWAYAT, LaporanPanel::new);
        halaman.put(HALAMAN_USER, () -> new UserPanel(authService));
    }

    private boolean adalahAdmin() {
        User user = authService.getCurrentUser();
        return user != null && user.isAdmin();
    }

    private boolean bolehMembuka(String kunci) {
        return !HALAMAN_ADMIN.contains(kunci) || adalahAdmin();
    }

    private JPanel buatLayarAplikasi() {
        JPanel layar = new JPanel(new BorderLayout());
        layar.add(buatSidebar(), BorderLayout.WEST);
        konten.setBackground(UIStyle.BACKGROUND);
        layar.add(konten, BorderLayout.CENTER);
        return layar;
    }

    private JPanel buatSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UIStyle.PRIMARY);
        sidebar.setBorder(BorderFactory.createEmptyBorder(16, 10, 16, 10));
        sidebar.setPreferredSize(new Dimension(190, 0));

        JLabel logo = new JLabel("ITLC Garage");
        logo.setForeground(Color.WHITE);
        logo.setFont(UIStyle.FONT_TITLE);
        logo.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(logo);
        lblUser.setForeground(new Color(0xB8C2D6));
        lblUser.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(lblUser);
        sidebar.add(Box.createVerticalStrut(20));

        for (String nama : halaman.keySet()) {
            JButton tombol = buatTombolNav(nama);
            tombolNav.put(nama, tombol);
            Component jarak = Box.createVerticalStrut(4);
            jarakNav.put(nama, jarak);
            sidebar.add(tombol);
            sidebar.add(jarak);
        }
        sidebar.add(Box.createVerticalGlue());

        JButton btnLogout = UIStyle.tombolBahaya("Logout");
        btnLogout.setAlignmentX(LEFT_ALIGNMENT);
        btnLogout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnLogout.addActionListener(e -> logout());
        sidebar.add(btnLogout);
        return sidebar;
    }

    /** Tombol navigasi dengan efek hover lewat MouseAdapter. */
    private JButton buatTombolNav(String nama) {
        JButton tombol = new JButton(nama);
        tombol.setFont(UIStyle.FONT_BOLD);
        tombol.setForeground(Color.WHITE);
        tombol.setBackground(UIStyle.PRIMARY);
        tombol.setOpaque(true);
        tombol.setFocusPainted(false);
        tombol.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        tombol.setHorizontalAlignment(JButton.LEFT);
        tombol.setAlignmentX(LEFT_ALIGNMENT);
        tombol.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        tombol.addActionListener(e -> tampilkan(nama));
        tombol.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!nama.equals(halamanAktif)) {
                    tombol.setBackground(new Color(0x2E3B5C));
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!nama.equals(halamanAktif)) {
                    tombol.setBackground(UIStyle.PRIMARY);
                }
            }
        });
        return tombol;
    }

    private JMenuBar buatMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu berkas = new JMenu("Berkas");
        berkas.add(itemHalaman("Beranda", HALAMAN_BERANDA));
        berkas.addSeparator();
        JMenuItem miKeluar = new JMenuItem("Keluar");
        miKeluar.addActionListener(e -> keluar());
        berkas.add(miKeluar);

        JMenu master = new JMenu("Data Master");
        master.add(itemHalaman("Pelanggan", HALAMAN_PELANGGAN));
        master.add(itemHalaman("Kendaraan", HALAMAN_KENDARAAN));
        if (adalahAdmin()) {
            master.add(itemHalaman("Sparepart", HALAMAN_SPAREPART));
            master.add(itemHalaman("Mekanik", HALAMAN_MEKANIK));
            master.addSeparator();
            master.add(itemHalaman("Kelola User", HALAMAN_USER));
        }

        JMenu transaksi = new JMenu("Transaksi");
        transaksi.add(itemHalaman("Order Servis", HALAMAN_ORDER));
        transaksi.add(itemHalaman("Laporan & Riwayat", HALAMAN_RIWAYAT));

        JMenu akun = new JMenu("Akun");
        JMenuItem miLogout = new JMenuItem("Logout");
        miLogout.addActionListener(e -> logout());
        akun.add(miLogout);

        bar.add(berkas);
        bar.add(master);
        bar.add(transaksi);
        bar.add(akun);
        return bar;
    }

    private JMenuItem itemHalaman(String teks, String kunciHalaman) {
        JMenuItem item = new JMenuItem(teks);
        item.addActionListener(e -> tampilkan(kunciHalaman));
        return item;
    }

    /** Membuka halaman dengan instansi baru agar data selalu terbaru. */
    public void tampilkan(String kunci) {
        Supplier<JPanel> pembuat = halaman.get(kunci);
        if (pembuat == null) {
            return;
        }
        if (!bolehMembuka(kunci)) {
            UIStyle.pesanPeringatan(this, "Halaman " + kunci + " khusus admin.");
            return;
        }
        for (java.awt.Component lama : konten.getComponents()) {
            if (kunci.equals(lama.getName())) {
                konten.remove(lama);
            }
        }
        JPanel panel = pembuat.get();
        panel.setName(kunci);
        konten.add(panel, kunci);
        kontenLayout.show(konten, kunci);
        konten.revalidate();
        konten.repaint();

        halamanAktif = kunci;
        for (Map.Entry<String, JButton> e : tombolNav.entrySet()) {
            e.getValue().setBackground(e.getKey().equals(kunci) ? UIStyle.ACCENT : UIStyle.PRIMARY);
        }
    }

    private void setelahLogin(User user) {
        lblUser.setText(user.getNamaLengkap() + " (" + user.getRole() + ")");
        for (Map.Entry<String, JButton> e : tombolNav.entrySet()) {
            boolean tampil = bolehMembuka(e.getKey());
            e.getValue().setVisible(tampil);
            jarakNav.get(e.getKey()).setVisible(tampil);
        }
        menuBar = buatMenuBar();
        setJMenuBar(menuBar);
        rootLayout.show(root, KARTU_APLIKASI);
        tampilkan(HALAMAN_BERANDA);
        revalidate();
    }

    private void tampilkanLogin() {
        setJMenuBar(null);
        loginPanel.reset();
        rootLayout.show(root, KARTU_LOGIN);
        revalidate();
    }

    private void logout() {
        if (UIStyle.konfirmasi(this, "Keluar dari akun " + authService.getCurrentUser().getUsername() + "?")) {
            authService.logout();
            tampilkanLogin();
        }
    }

    private void keluar() {
        if (UIStyle.konfirmasi(this, "Tutup aplikasi?")) {
            dispose();
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UIStyle.terapkanTema();
            new MainFrame().setVisible(true);
        });
    }
}
