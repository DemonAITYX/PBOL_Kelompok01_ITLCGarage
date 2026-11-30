package view;

import exception.BusinessException;
import model.DetailServis;
import model.LaporanOrder;
import model.OrderServis;
import model.RekapMekanik;
import service.LaporanService;
import service.OrderServisService;
import util.CsvExporter;
import util.FormatUtil;
import util.UIStyle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Layar Laporan &amp; Riwayat. Filter tanggal dan status, tab Riwayat Order (klik ganda untuk rincian,
 * dropdown di bawah tabel untuk mengubah status) dan tab Rekap Mekanik, omzet sesuai filter, serta ekspor
 * tabel yang sedang tampil ke .csv/.txt. Hanya UI; logika ada di LaporanService dan OrderServisService.
 */
public class LaporanPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final String[] KOLOM_RIWAYAT =
            {"No. Order", "Tanggal", "Pelanggan", "No. Polisi", "Mekanik", "Keluhan", "Biaya Jasa", "Total", "Status"};
    private static final String[] KOLOM_REKAP = {"Mekanik", "Jumlah Order", "Total Pendapatan"};
    private static final String[] PILIHAN_STATUS = {LaporanService.SEMUA_STATUS,
            OrderServis.STATUS_BARU, OrderServis.STATUS_PROSES, OrderServis.STATUS_SELESAI};

    private final transient LaporanService laporanService;
    private final transient OrderServisService orderService;

    private final JTextField txtDari = new JTextField(9);
    private final JTextField txtSampai = new JTextField(9);
    private final JComboBox<String> cbStatus = new JComboBox<>(PILIHAN_STATUS);
    private final JLabel lblOmzet = new JLabel(" ");
    private final JComboBox<String> cbUbahStatus = new JComboBox<>();
    private final JButton btnUbahStatus = UIStyle.tombolUtama("Simpan Status");
    private final JLabel lblOrderTerpilih = new JLabel(" ");
    private final JTabbedPane tab = new JTabbedPane();
    private final DefaultTableModel modelRiwayat = modelBacaSaja(KOLOM_RIWAYAT);
    private final DefaultTableModel modelRekap = modelBacaSaja(KOLOM_REKAP);
    private final JTable tabelRiwayat = new JTable(modelRiwayat);
    private final JTable tabelRekap = new JTable(modelRekap);
    /** Isi tabel riwayat; urutannya sama dengan baris tabel. */
    private final transient List<LaporanOrder> data = new ArrayList<>();

    public LaporanPanel() {
        this(new LaporanService(), new OrderServisService());
    }

    // Overloading: service bisa diganti (mis. untuk pengujian)
    public LaporanPanel(LaporanService laporanService, OrderServisService orderService) {
        this.laporanService = laporanService;
        this.orderService = orderService;
        setLayout(new BorderLayout(8, 8));
        setBackground(UIStyle.BACKGROUND);
        setBorder(UIStyle.paddingPanel());

        JPanel atas = new JPanel(new BorderLayout(0, 8));
        atas.setOpaque(false);
        atas.add(UIStyle.judul("Laporan & Riwayat Order"), BorderLayout.NORTH);
        atas.add(buatBarFilter(), BorderLayout.CENTER);
        add(atas, BorderLayout.NORTH);

        UIStyle.stylisTabel(tabelRiwayat);
        UIStyle.stylisTabel(tabelRekap);
        // Lebar awal per kolom agar tanggal dan nama tidak terpotong (urutan sama dengan KOLOM_RIWAYAT)
        int[] lebar = {55, 125, 125, 95, 80, 140, 95, 95, 75};
        for (int i = 0; i < lebar.length; i++) {
            tabelRiwayat.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
        tab.addTab("Riwayat Order", new JScrollPane(tabelRiwayat));
        tab.addTab("Rekap per Mekanik", new JScrollPane(tabelRekap));
        add(tab, BorderLayout.CENTER);

        lblOmzet.setFont(UIStyle.FONT_BOLD);
        // Tombol ekspor di bar bawah agar tidak terpotong pada jendela sempit (bar filter sudah penuh)
        JButton btnCsv = UIStyle.tombolSekunder("Ekspor CSV");
        btnCsv.addActionListener(e -> ekspor("csv"));
        JButton btnTxt = UIStyle.tombolSekunder("Ekspor TXT");
        btnTxt.addActionListener(e -> ekspor("txt"));
        JPanel panelEkspor = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panelEkspor.setOpaque(false);
        panelEkspor.add(btnCsv);
        panelEkspor.add(btnTxt);
        JPanel bawah = new JPanel(new BorderLayout(12, 0));
        bawah.setOpaque(false);
        bawah.add(panelEkspor, BorderLayout.WEST);
        bawah.add(lblOmzet, BorderLayout.EAST);

        JPanel selatan = new JPanel(new BorderLayout(0, 6));
        selatan.setOpaque(false);
        selatan.add(buatPanelStatus(), BorderLayout.NORTH);
        selatan.add(bawah, BorderLayout.SOUTH);
        add(selatan, BorderLayout.SOUTH);

        pasangMouse();
        muatData();
        perbaruiKontrolStatus();
    }

    /** Dropdown untuk mengubah status order yang dipilih di tabel Riwayat. */
    private JPanel buatPanelStatus() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panel.setOpaque(false);
        btnUbahStatus.addActionListener(e -> terapkanStatus());
        lblOrderTerpilih.setFont(UIStyle.FONT_BOLD);
        panel.add(new JLabel("Ubah status:"));
        panel.add(cbUbahStatus);
        panel.add(btnUbahStatus);
        panel.add(lblOrderTerpilih);
        return panel;
    }

    private JPanel buatBarFilter() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        bar.setOpaque(false);
        txtDari.setToolTipText("dd/MM/yyyy, kosong = tanpa batas");
        txtSampai.setToolTipText("dd/MM/yyyy, kosong = tanpa batas");
        bar.add(new JLabel("Dari"));
        bar.add(txtDari);
        bar.add(new JLabel("Sampai"));
        bar.add(txtSampai);
        bar.add(new JLabel("Status"));
        bar.add(cbStatus);

        JButton btnTerapkan = UIStyle.tombolUtama("Terapkan");
        btnTerapkan.addActionListener(e -> muatData());
        JButton btnReset = UIStyle.tombolSekunder("Reset");
        btnReset.addActionListener(e -> {
            txtDari.setText("");
            txtSampai.setText("");
            cbStatus.setSelectedIndex(0);
            muatData();
        });
        bar.add(btnTerapkan);
        bar.add(btnReset);
        return bar;
    }

    /** Memuat ulang laporan sesuai filter. Filter yang tidak valid ditampilkan sebagai pesan. */
    public void muatData() {
        try {
            LocalDate dari = FormatUtil.parseTanggal(txtDari.getText());
            LocalDate sampai = FormatUtil.parseTanggal(txtSampai.getText());
            String status = (String) cbStatus.getSelectedItem();

            List<LaporanOrder> riwayat = laporanService.getRiwayat(dari, sampai, status);
            List<RekapMekanik> rekap = laporanService.getRekapPerMekanik(dari, sampai, status);

            data.clear();
            data.addAll(riwayat);
            modelRiwayat.setRowCount(0);
            for (LaporanOrder o : riwayat) {
                modelRiwayat.addRow(new Object[]{
                        "#" + o.getIdOrder(),
                        FormatUtil.formatTanggalWaktu(o.getTanggal()),
                        o.getNamaPelanggan(),
                        o.getNoPolisi(),
                        o.getNamaMekanik(),
                        o.getKeluhan(),
                        FormatUtil.formatRupiah(o.getBiayaJasa()),
                        FormatUtil.formatRupiah(o.getTotalBiaya()),
                        o.getStatus()});
            }
            modelRekap.setRowCount(0);
            for (RekapMekanik r : rekap) {
                modelRekap.addRow(new Object[]{
                        r.getNamaMekanik(),
                        r.getJumlahOrder(),
                        FormatUtil.formatRupiah(r.getTotalPendapatan())});
            }
            lblOmzet.setText(riwayat.size() + " order  |  Omzet sesuai filter: "
                    + FormatUtil.formatRupiah(laporanService.hitungOmzet(riwayat)));
        } catch (BusinessException e) {
            UIStyle.pesanPeringatan(this, e.getMessage());
        }
    }

    private void ekspor(String ekstensi) {
        boolean riwayat = tab.getSelectedIndex() == 0;
        DefaultTableModel model = riwayat ? modelRiwayat : modelRekap;

        JFileChooser pilih = new JFileChooser();
        pilih.setDialogTitle("Simpan " + (riwayat ? "riwayat order" : "rekap mekanik"));
        pilih.setFileFilter(new FileNameExtensionFilter(ekstensi.toUpperCase(Locale.ROOT) + " (*." + ekstensi + ")", ekstensi));
        pilih.setSelectedFile(new File((riwayat ? "riwayat-order." : "rekap-mekanik.") + ekstensi));
        if (pilih.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File berkas = pilih.getSelectedFile();
        if (!berkas.getName().toLowerCase(Locale.ROOT).endsWith("." + ekstensi)) {
            berkas = new File(berkas.getParentFile(), berkas.getName() + "." + ekstensi);
        }
        if (berkas.exists() && !UIStyle.konfirmasi(this, berkas.getName() + " sudah ada. Timpa?")) {
            return;
        }
        try {
            String[] header = new String[model.getColumnCount()];
            for (int i = 0; i < header.length; i++) {
                header[i] = model.getColumnName(i);
            }
            List<String[]> baris = new ArrayList<>();
            for (int r = 0; r < model.getRowCount(); r++) {
                String[] sel = new String[header.length];
                for (int c = 0; c < sel.length; c++) {
                    sel[c] = String.valueOf(model.getValueAt(r, c));
                }
                baris.add(sel);
            }
            CsvExporter.eksporKe(berkas, header, baris);
            UIStyle.pesanInfo(this, baris.size() + " baris diekspor ke:\n" + berkas.getAbsolutePath());
        } catch (BusinessException e) {
            UIStyle.pesanPeringatan(this, e.getMessage());
        }
    }

    private void pasangMouse() {
        tabelRiwayat.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                perbaruiKontrolStatus();
            }
        });
        tabelRiwayat.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && e.getButton() == MouseEvent.BUTTON1) {
                    int baris = tabelRiwayat.rowAtPoint(e.getPoint());
                    if (baris >= 0) {
                        tampilkanRincian(data.get(baris).getIdOrder());
                    }
                }
            }
        });
    }

    private void tampilkanRincian(int idOrder) {
        try {
            OrderServis order = orderService.getById(idOrder);
            StringBuilder sb = new StringBuilder();
            sb.append("Order #").append(order.getId()).append(" (").append(order.getStatus()).append(")\n");
            sb.append("Keluhan: ").append(order.getKeluhan()).append("\n");
            sb.append("Biaya jasa: ").append(FormatUtil.formatRupiah(order.getBiayaJasa())).append("\n\n");
            if (order.getDetails().isEmpty()) {
                sb.append("(tanpa sparepart)\n");
            }
            for (DetailServis d : order.getDetails()) {
                sb.append("- ").append(d.getNamaSparepart()).append(" x").append(d.getJumlah())
                        .append(" @ ").append(FormatUtil.formatRupiah(d.getHargaSatuan()))
                        .append(" = ").append(FormatUtil.formatRupiah(d.getSubtotal())).append("\n");
            }
            sb.append("\nTotal: ").append(FormatUtil.formatRupiah(order.getTotalBiaya()));
            UIStyle.pesanInfo(this, sb.toString());
        } catch (BusinessException e) {
            UIStyle.pesanPeringatan(this, e.getMessage());
        }
    }

    /** Mengisi dropdown status sesuai order yang dipilih di tabel Riwayat. */
    private void perbaruiKontrolStatus() {
        int baris = tabelRiwayat.getSelectedRow();
        cbUbahStatus.removeAllItems();
        if (baris < 0 || baris >= data.size()) {
            lblOrderTerpilih.setText("Pilih order di tabel untuk mengubah statusnya");
            cbUbahStatus.setEnabled(false);
            btnUbahStatus.setEnabled(false);
            return;
        }
        LaporanOrder order = data.get(baris);
        List<String> pilihan = orderService.getStatusTersedia(order.getStatus());
        for (String status : pilihan) {
            cbUbahStatus.addItem(status);
        }
        cbUbahStatus.setSelectedIndex(0);
        boolean bisaDiubah = pilihan.size() > 1;
        cbUbahStatus.setEnabled(bisaDiubah);
        btnUbahStatus.setEnabled(bisaDiubah);
        lblOrderTerpilih.setText("Order #" + order.getIdOrder() + (bisaDiubah ? "" : " (sudah selesai)"));
    }

    private void terapkanStatus() {
        int baris = tabelRiwayat.getSelectedRow();
        String baru = (String) cbUbahStatus.getSelectedItem();
        if (baris < 0 || baru == null) {
            return;
        }
        LaporanOrder order = data.get(baris);
        if (baru.equals(order.getStatus())) {
            UIStyle.pesanInfo(this, "Pilih status berikutnya di dropdown terlebih dahulu.");
            return;
        }
        if (!UIStyle.konfirmasi(this, "Ubah status order #" + order.getIdOrder() + " dari "
                + order.getStatus() + " ke " + baru + "?\nStatus tidak dapat dimundurkan.")) {
            return;
        }
        try {
            orderService.ubahStatus(order.getIdOrder(), baru);
            muatData();
        } catch (BusinessException e) {
            UIStyle.pesanPeringatan(this, e.getMessage());
        }
    }

    private static DefaultTableModel modelBacaSaja(String[] kolom) {
        return new DefaultTableModel(kolom, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }
}
