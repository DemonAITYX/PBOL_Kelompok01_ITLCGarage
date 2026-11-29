package view;

import exception.BusinessException;
import model.Mekanik;
import model.Sparepart;
import util.FormatUtil;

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
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Kerangka layar Transaksi Order Servis. Masih memakai DATA DUMMY; belum tersambung
 * ke OrderServisService. Hanya menangani UI dan event (tanpa SQL).
 * Dipasang sebagai kartu di MainFrame (CardLayout).
 */
public class TransaksiPanel extends JPanel {

    /** Pilihan sederhana (id + label) untuk combo pelanggan dan kendaraan dummy. */
    private static class Pilihan {
        final int id;
        final String label;

        Pilihan(int id, String label) {
            this.id = id;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private static final String[] KOLOM = {"Sparepart", "Jumlah", "Harga", "Subtotal"};

    private final JComboBox<Pilihan> cbPelanggan = new JComboBox<>();
    private final JComboBox<Pilihan> cbKendaraan = new JComboBox<>();
    private final JComboBox<Mekanik> cbMekanik = new JComboBox<>();
    private final JTextField tfKeluhan = new JTextField(24);
    private final JTextField tfBiayaJasa = new JTextField("0", 12);
    private final JComboBox<Sparepart> cbSparepart = new JComboBox<>();
    private final JSpinner spJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final DefaultTableModel tabelModel = new DefaultTableModel(KOLOM, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(tabelModel);
    private final JLabel lblTotal = new JLabel("Total: Rp 0");

    public TransaksiPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        muatDataDummy();
        add(buatForm(), BorderLayout.NORTH);
        add(buatTabel(), BorderLayout.CENTER);
        add(buatFooter(), BorderLayout.SOUTH);
        pasangPopupMenu();
    }

    private void muatDataDummy() {
        cbPelanggan.addItem(new Pilihan(1, "Budi Santoso"));
        cbPelanggan.addItem(new Pilihan(2, "Siti Rahma"));
        cbKendaraan.addItem(new Pilihan(1, "BK 1234 AB - Honda Beat"));
        cbKendaraan.addItem(new Pilihan(2, "BK 5678 CD - Yamaha NMAX"));
        cbMekanik.addItem(new Mekanik(1, "Andi", "081111111111", "Mesin"));
        cbMekanik.addItem(new Mekanik(2, "Joko", "082222222222", "Kelistrikan"));
        cbSparepart.addItem(new Sparepart(1, "SP-001", "Oli Mesin 1L", 55000, 20));
        cbSparepart.addItem(new Sparepart(2, "SP-002", "Kampas Rem Depan", 85000, 10));
        cbSparepart.addItem(new Sparepart(3, "SP-003", "Busi", 25000, 4));

        // Combo Mekanik/Sparepart menampilkan getDisplayName() (polymorphism pada AbstractEntity)
        DefaultListCellRenderer renderer = new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                Object tampil = value instanceof model.AbstractEntity
                        ? ((model.AbstractEntity) value).getDisplayName() : value;
                return super.getListCellRendererComponent(list, tampil, index, selected, focus);
            }
        };
        cbMekanik.setRenderer(renderer);
        cbSparepart.setRenderer(renderer);
    }

    private JPanel buatForm() {
        JPanel form = new JPanel(new GridBagLayout());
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
        tfBiayaJasa.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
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
        panel.setBorder(BorderFactory.createTitledBorder("Sparepart Dipakai"));

        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnTambah = new JButton("Tambah Sparepart");
        btnTambah.addActionListener(e -> tambahSparepart());
        atas.add(cbSparepart);
        atas.add(new JLabel("Jumlah"));
        atas.add(spJumlah);
        atas.add(btnTambah);

        tabel.setFillsViewportHeight(true);
        panel.add(atas, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabel), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        JButton btnSimpan = new JButton("Simpan Order");
        btnSimpan.addActionListener(e -> simpan());
        JButton btnReset = new JButton("Reset");
        btnReset.addActionListener(e -> reset());

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT));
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
        if (jumlah > sp.getStok()) {
            JOptionPane.showMessageDialog(this,
                    "Stok " + sp.getNama() + " tidak cukup. Sisa stok: " + sp.getStok() + ".",
                    "Stok Tidak Cukup", JOptionPane.WARNING_MESSAGE);
            return;
        }
        tabelModel.addRow(new Object[]{
                sp.getDisplayName(), jumlah,
                FormatUtil.formatRupiah(sp.getHarga()),
                FormatUtil.formatRupiah(sp.getHarga() * jumlah)});
        hitungTotal();
    }

    private void hapusBarisTerpilih() {
        int baris = tabel.getSelectedRow();
        if (baris >= 0) {
            tabelModel.removeRow(baris);
            hitungTotal();
        }
    }

    private double biayaJasa() throws BusinessException {
        double nilai = FormatUtil.parseRupiah(tfBiayaJasa.getText());
        if (nilai < 0) {
            throw new BusinessException("Biaya jasa tidak boleh negatif.");
        }
        return nilai;
    }

    private double totalSparepart() {
        double total = 0;
        for (int i = 0; i < tabelModel.getRowCount(); i++) {
            int jumlah = (Integer) tabelModel.getValueAt(i, 1);
            String harga = (String) tabelModel.getValueAt(i, 2);
            try {
                total += jumlah * FormatUtil.parseRupiah(harga);
            } catch (BusinessException e) {
                // Nilai kolom dibuat oleh formatRupiah sendiri, jadi tidak mungkin tidak valid
                throw new IllegalStateException(e);
            }
        }
        return total;
    }

    private void hitungTotal() {
        try {
            lblTotal.setText("Total: " + FormatUtil.formatRupiah(biayaJasa() + totalSparepart()));
        } catch (BusinessException e) {
            lblTotal.setText("Total: -");
        }
    }

    private void simpan() {
        try {
            if (tfKeluhan.getText().trim().isEmpty()) {
                throw new BusinessException("Keluhan wajib diisi.");
            }
            double total = biayaJasa() + totalSparepart();
            if (total <= 0) {
                throw new BusinessException("Isi biaya jasa atau tambahkan minimal satu sparepart.");
            }
            // TODO sambungkan: panggil OrderServisService.buatOrder(...) setelah modul Yosua di-merge
            JOptionPane.showMessageDialog(this,
                    "Mode dummy: order belum disimpan ke database.\nTotal: " + FormatUtil.formatRupiah(total),
                    "Simpan Order", JOptionPane.INFORMATION_MESSAGE);
        } catch (BusinessException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Validasi", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void reset() {
        tfKeluhan.setText("");
        tfBiayaJasa.setText("0");
        tabelModel.setRowCount(0);
        spJumlah.setValue(1);
        hitungTotal();
    }
}
