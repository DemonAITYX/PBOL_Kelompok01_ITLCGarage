package view;

import exception.BusinessException;
import model.AbstractEntity;
import model.DetailServis;
import model.Kendaraan;
import model.Mekanik;
import model.OrderServis;
import model.Pelanggan;
import model.Sparepart;
import service.KendaraanService;
import service.MekanikService;
import service.OrderServisService;
import service.PelangganService;
import service.SparepartService;
import util.FormatUtil;
import util.UIStyle;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Layar Transaksi Order Servis. Hanya menangani UI dan event; seluruh aturan bisnis
 * (validasi, kalkulasi, potong stok) ada di OrderServisService.
 * Dipasang sebagai kartu di MainFrame (CardLayout).
 *
 * Pelanggan, kendaraan (hanya milik pelanggan terpilih), mekanik, dan sparepart
 * diambil dari database lewat service.
 */
public class TransaksiPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final String[] KOLOM = {"Sparepart", "Jumlah", "Harga", "Subtotal"};

    private final transient OrderServisService orderService;
    private final transient SparepartService sparepartService;
    private final transient MekanikService mekanikService;
    private final transient PelangganService pelangganService;
    private final transient KendaraanService kendaraanService;

    private final JComboBox<Pelanggan> cbPelanggan = new JComboBox<>();
    private final JComboBox<Kendaraan> cbKendaraan = new JComboBox<>();
    private final JComboBox<Mekanik> cbMekanik = new JComboBox<>();
    private final JTextField tfKeluhan = new JTextField(24);
    private final JTextField tfBiayaJasa = new JTextField("0", 12);
    private final JComboBox<Sparepart> cbSparepart = new JComboBox<>();
    private final JSpinner spJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final DefaultTableModel tabelModel = new DefaultTableModel(KOLOM, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(tabelModel);
    private final JLabel lblTotal = new JLabel("Total: Rp 0");

    /** Isi keranjang; urutannya selalu sama dengan baris tabel. */
    private final List<DetailServis> keranjang = new ArrayList<>();

    public TransaksiPanel() {
        this(new OrderServisService(), new SparepartService(), new MekanikService(),
                new PelangganService(), new KendaraanService());
    }

    // Overloading: dependensi bisa diganti (mis. untuk pengujian)
    public TransaksiPanel(OrderServisService orderService, SparepartService sparepartService,
                          MekanikService mekanikService, PelangganService pelangganService,
                          KendaraanService kendaraanService) {
        this.orderService = orderService;
        this.sparepartService = sparepartService;
        this.mekanikService = mekanikService;
        this.pelangganService = pelangganService;
        this.kendaraanService = kendaraanService;

        setLayout(new BorderLayout(10, 10));
        setBackground(UIStyle.BACKGROUND);
        setBorder(UIStyle.paddingPanel());
        pasangRenderer();
        cbPelanggan.addActionListener(e -> muatKendaraanPelanggan());
        muatDataMaster();
        JPanel atas = new JPanel(new BorderLayout(0, 8));
        atas.setOpaque(false);
        atas.add(UIStyle.judul("Order Servis"), BorderLayout.NORTH);
        atas.add(buatForm(), BorderLayout.CENTER);
        add(atas, BorderLayout.NORTH);
        add(buatTabel(), BorderLayout.CENTER);
        add(buatFooter(), BorderLayout.SOUTH);
        pasangPopupMenu();
    }

    /** Combo Mekanik/Sparepart menampilkan getDisplayName() (polymorphism pada AbstractEntity). */
    private void pasangRenderer() {
        DefaultListCellRenderer renderer = new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                Object tampil = value instanceof AbstractEntity
                        ? ((AbstractEntity) value).getDisplayName() : value;
                return super.getListCellRendererComponent(list, tampil, index, selected, focus);
            }
        };
        cbMekanik.setRenderer(renderer);
        cbSparepart.setRenderer(renderer);
        cbPelanggan.setRenderer(renderer);
        cbKendaraan.setRenderer(renderer);
    }

    /** Mengisi combo kendaraan dengan kendaraan milik pelanggan yang sedang dipilih. */
    private void muatKendaraanPelanggan() {
        cbKendaraan.removeAllItems();
        Pelanggan pelanggan = (Pelanggan) cbPelanggan.getSelectedItem();
        if (pelanggan == null) {
            return;
        }
        try {
            for (Kendaraan k : kendaraanService.getByPelanggan(pelanggan.getId())) {
                cbKendaraan.addItem(k);
            }
        } catch (BusinessException e) {
            tampilkanError(e);
        }
    }

    /** Memuat pelanggan, mekanik, dan sparepart dari database lewat service. */
    private void muatDataMaster() {
        cbPelanggan.removeAllItems();
        cbMekanik.removeAllItems();
        cbSparepart.removeAllItems();
        try {
            for (Pelanggan p : pelangganService.getAll()) {
                cbPelanggan.addItem(p); // pemilihan otomatis memicu muatKendaraanPelanggan()
            }
            for (Mekanik m : mekanikService.getAll()) {
                cbMekanik.addItem(m);
            }
            for (Sparepart sp : sparepartService.getAll()) {
                cbSparepart.addItem(sp);
            }
        } catch (BusinessException e) {
            tampilkanError(e);
        }
    }

    private JPanel buatForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(BorderFactory.createTitledBorder("Data Order"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        tambahBaris(form, c, 0, "Pelanggan", cbPelanggan);
        tambahBaris(form, c, 1, "Kendaraan", cbKendaraan);
        tambahBaris(form, c, 2, "Mekanik", cbMekanik);
        tambahBaris(form, c, 3, "Keluhan", tfKeluhan);
        tambahBaris(form, c, 4, "Biaya Jasa (Rp)", tfBiayaJasa);

        tfBiayaJasa.addActionListener(e -> hitungTotal());
        tfBiayaJasa.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                hitungTotal();
            }
        });
        return form;
    }

    private void tambahBaris(JPanel panel, GridBagConstraints c, int baris, String label, Component input) {
        c.gridy = baris;
        c.gridx = 0;
        c.weightx = 0;
        panel.add(new JLabel(label), c);
        c.gridx = 1;
        c.weightx = 1;
        panel.add(input, c);
    }

    private JPanel buatTabel() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder("Sparepart Dipakai"));

        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        atas.setOpaque(false);
        JButton btnTambah = UIStyle.tombolUtama("Tambah Sparepart");
        btnTambah.addActionListener(e -> tambahSparepart());
        atas.add(cbSparepart);
        atas.add(new JLabel("Jumlah"));
        atas.add(spJumlah);
        atas.add(btnTambah);

        UIStyle.stylisTabel(tabel);
        panel.add(atas, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabel), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        JButton btnSimpan = UIStyle.tombolUtama("Simpan Order");
        btnSimpan.addActionListener(e -> simpan());
        JButton btnReset = UIStyle.tombolSekunder("Reset");
        btnReset.addActionListener(e -> reset());
        lblTotal.setFont(UIStyle.FONT_TITLE);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        kanan.setOpaque(false);
        kanan.add(btnReset);
        kanan.add(btnSimpan);
        footer.add(lblTotal, BorderLayout.WEST);
        footer.add(kanan, BorderLayout.EAST);
        return footer;
    }

    /** Klik kanan pada baris tabel untuk menghapusnya (JPopupMenu + MouseAdapter). */
    private void pasangPopupMenu() {
        JPopupMenu menu = new JPopupMenu();
        JMenuItem hapus = new JMenuItem("Hapus baris");
        hapus.addActionListener(e -> hapusBarisTerpilih());
        menu.add(hapus);

        tabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                tampilkanMenu(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                tampilkanMenu(e);
            }

            private void tampilkanMenu(MouseEvent e) {
                if (!e.isPopupTrigger()) {
                    return;
                }
                int baris = tabel.rowAtPoint(e.getPoint());
                if (baris >= 0) {
                    tabel.setRowSelectionInterval(baris, baris);
                    menu.show(tabel, e.getX(), e.getY());
                }
            }
        });
    }

    private void tambahSparepart() {
        Sparepart sp = (Sparepart) cbSparepart.getSelectedItem();
        if (sp == null) {
            return;
        }
        int jumlah = (Integer) spJumlah.getValue();
        int sudahDiKeranjang = 0;
        for (DetailServis d : keranjang) {
            if (d.getIdSparepart() == sp.getId()) {
                sudahDiKeranjang += d.getJumlah();
            }
        }
        // Pengecekan cepat agar pengguna langsung tahu; keputusan akhir tetap di service
        if (sudahDiKeranjang + jumlah > sp.getStok()) {
            JOptionPane.showMessageDialog(this,
                    "Stok " + sp.getNama() + " tidak cukup. Sisa stok: " + sp.getStok()
                            + ", sudah di daftar: " + sudahDiKeranjang + ".",
                    "Stok Tidak Cukup", JOptionPane.WARNING_MESSAGE);
            return;
        }
        DetailServis detail = new DetailServis(sp.getId(), sp.getNama(), jumlah, sp.getHarga());
        keranjang.add(detail);
        tabelModel.addRow(new Object[]{
                sp.getDisplayName(), jumlah,
                FormatUtil.formatRupiah(sp.getHarga()),
                FormatUtil.formatRupiah(detail.getSubtotal())});
        hitungTotal();
    }

    private void hapusBarisTerpilih() {
        int baris = tabel.getSelectedRow();
        if (baris >= 0) {
            keranjang.remove(baris);
            tabelModel.removeRow(baris);
            hitungTotal();
        }
    }

    private void hitungTotal() {
        try {
            double biayaJasa = FormatUtil.parseRupiah(tfBiayaJasa.getText());
            lblTotal.setText("Total: " + FormatUtil.formatRupiah(orderService.hitungTotal(biayaJasa, keranjang)));
        } catch (BusinessException e) {
            lblTotal.setText("Total: -");
        }
    }

    private void simpan() {
        Pelanggan pelanggan = (Pelanggan) cbPelanggan.getSelectedItem();
        Kendaraan kendaraan = (Kendaraan) cbKendaraan.getSelectedItem();
        Mekanik mekanik = (Mekanik) cbMekanik.getSelectedItem();
        try {
            double biayaJasa = FormatUtil.parseRupiah(tfBiayaJasa.getText());
            OrderServis order = orderService.buatOrder(
                    pelanggan == null ? 0 : pelanggan.getId(),
                    kendaraan == null ? 0 : kendaraan.getId(),
                    mekanik == null ? 0 : mekanik.getId(),
                    tfKeluhan.getText(), biayaJasa, keranjang);
            JOptionPane.showMessageDialog(this,
                    "Order #" + order.getId() + " berhasil disimpan.\nTotal: "
                            + FormatUtil.formatRupiah(order.getTotalBiaya()),
                    "Order Tersimpan", JOptionPane.INFORMATION_MESSAGE);
            reset();
            muatDataMaster(); // stok sparepart sudah berubah
        } catch (BusinessException e) {
            tampilkanError(e);
        }
    }

    private void reset() {
        tfKeluhan.setText("");
        tfBiayaJasa.setText("0");
        keranjang.clear();
        tabelModel.setRowCount(0);
        spJumlah.setValue(1);
        hitungTotal();
    }

    private void tampilkanError(BusinessException e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
    }
}
