package view;

import exception.BusinessException;
import model.OrderServis;
import model.Sparepart;
import service.OrderServisService;
import service.PelangganService;
import service.SparepartService;
import util.FormatUtil;
import util.UIStyle;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;

/**
 * Beranda: ringkasan jumlah order per status, pendapatan dari order selesai,
 * jumlah pelanggan, dan daftar sparepart yang stoknya menipis. Hanya menampilkan data
 * dari service.
 */
public class DashboardPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final transient OrderServisService orderService;
    private final transient SparepartService sparepartService;
    private final transient PelangganService pelangganService;

    private final JLabel lblBaru = new JLabel("-");
    private final JLabel lblProses = new JLabel("-");
    private final JLabel lblSelesai = new JLabel("-");
    private final JLabel lblPendapatan = new JLabel("-");
    private final JLabel lblPelanggan = new JLabel("-");
    private final JLabel lblMenipis = new JLabel("-");
    private final JLabel lblPesan = new JLabel(" ");
    private final DefaultTableModel tabelMenipis =
            new DefaultTableModel(new Object[]{"Kode", "Nama", "Stok"}, 0) {
                private static final long serialVersionUID = 1L;

                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    public DashboardPanel() {
        this(new OrderServisService(), new SparepartService(), new PelangganService());
    }

    // Overloading: service bisa diganti (mis. untuk pengujian)
    public DashboardPanel(OrderServisService orderService, SparepartService sparepartService,
                          PelangganService pelangganService) {
        this.orderService = orderService;
        this.sparepartService = sparepartService;
        this.pelangganService = pelangganService;

        setLayout(new BorderLayout(12, 12));
        setBackground(UIStyle.BACKGROUND);
        setBorder(UIStyle.paddingPanel());

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        atas.add(UIStyle.judul("Beranda"), BorderLayout.NORTH);
        lblPesan.setForeground(UIStyle.DANGER);
        atas.add(lblPesan, BorderLayout.SOUTH);

        JPanel kartu = new JPanel(new GridLayout(2, 3, 12, 12));
        kartu.setOpaque(false);
        kartu.add(UIStyle.kartuStatistik("Order Baru", lblBaru, UIStyle.ACCENT));
        kartu.add(UIStyle.kartuStatistik("Order Diproses", lblProses, UIStyle.PRIMARY));
        kartu.add(UIStyle.kartuStatistik("Order Selesai", lblSelesai, UIStyle.SUCCESS));
        kartu.add(UIStyle.kartuStatistik("Pendapatan (order selesai)", lblPendapatan, UIStyle.SUCCESS));
        kartu.add(UIStyle.kartuStatistik("Jumlah Pelanggan", lblPelanggan, UIStyle.MUTED));
        kartu.add(UIStyle.kartuStatistik("Sparepart Stok Menipis", lblMenipis, UIStyle.DANGER));

        JTable tabel = new JTable(tabelMenipis);
        UIStyle.stylisTabel(tabel);
        JPanel panelTabel = new JPanel(new BorderLayout(0, 6));
        panelTabel.setOpaque(false);
        JLabel judulTabel = new JLabel("Perlu restock (stok <= " + SparepartService.BATAS_STOK_MENIPIS + ")");
        judulTabel.setFont(UIStyle.FONT_BOLD);
        panelTabel.add(judulTabel, BorderLayout.NORTH);
        panelTabel.add(new JScrollPane(tabel), BorderLayout.CENTER);
        panelTabel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        add(atas, BorderLayout.NORTH);
        add(kartu, BorderLayout.CENTER);
        add(panelTabel, BorderLayout.SOUTH);
        panelTabel.setPreferredSize(new java.awt.Dimension(0, 190));
        muatData();
    }

    /** Memuat ulang seluruh angka dari service. */
    public final void muatData() {
        lblPesan.setText(" ");
        try {
            int baru = 0;
            int proses = 0;
            int selesai = 0;
            double pendapatan = 0;
            for (OrderServis o : orderService.getAll()) {
                if (OrderServis.STATUS_BARU.equals(o.getStatus())) {
                    baru++;
                } else if (OrderServis.STATUS_PROSES.equals(o.getStatus())) {
                    proses++;
                } else if (OrderServis.STATUS_SELESAI.equals(o.getStatus())) {
                    selesai++;
                    pendapatan += o.getTotalBiaya();
                }
            }
            lblBaru.setText(String.valueOf(baru));
            lblProses.setText(String.valueOf(proses));
            lblSelesai.setText(String.valueOf(selesai));
            lblPendapatan.setText(FormatUtil.formatRupiah(pendapatan));
            lblPelanggan.setText(String.valueOf(pelangganService.getAll().size()));

            List<Sparepart> menipis = sparepartService.getStokMenipis();
            lblMenipis.setText(String.valueOf(menipis.size()));
            tabelMenipis.setRowCount(0);
            for (Sparepart sp : menipis) {
                tabelMenipis.addRow(new Object[]{sp.getKode(), sp.getNama(), sp.getStok()});
            }
        } catch (BusinessException e) {
            lblPesan.setText(e.getMessage());
        }
    }

    /** Hanya untuk pengujian. */
    String teksPendapatan() {
        return lblPendapatan.getText();
    }

    String teksMenipis() {
        return lblMenipis.getText();
    }
}
