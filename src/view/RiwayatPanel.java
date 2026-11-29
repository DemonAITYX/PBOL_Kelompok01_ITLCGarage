package view;

import exception.BusinessException;
import model.DetailServis;
import model.OrderServis;
import service.OrderServisService;
import util.FormatUtil;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Layar Riwayat Order Servis (tabel baca-saja). Klik ganda untuk melihat rincian sparepart,
 * klik kanan untuk memajukan status. Hanya UI; logika ada di OrderServisService.
 */
public class RiwayatPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final String[] KOLOM =
            {"No. Order", "Tanggal", "Pelanggan", "Kendaraan", "Mekanik", "Keluhan", "Biaya Jasa", "Total", "Status"};

    private final OrderServisService orderService;
    private final DefaultTableModel tabelModel = new DefaultTableModel(KOLOM, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(tabelModel);
    /** Isi tabel; urutannya sama dengan baris tabel. */
    private final List<OrderServis> data = new ArrayList<>();

    public RiwayatPanel() {
        this(new OrderServisService());
    }

    // Overloading: service bisa diganti (mis. untuk pengujian)
    public RiwayatPanel(OrderServisService orderService) {
        this.orderService = orderService;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JButton btnMuat = new JButton("Muat Ulang");
        btnMuat.addActionListener(e -> muatData());
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        atas.add(btnMuat);

        tabel.setFillsViewportHeight(true);
        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        pasangMouse();
        muatData();
    }

    /** Memuat ulang riwayat dari database. Dipanggil juga saat kartu ini ditampilkan. */
    public void muatData() {
        try {
            List<OrderServis> hasil = orderService.getAll();
            data.clear();
            data.addAll(hasil);
            tabelModel.setRowCount(0);
            for (OrderServis o : hasil) {
                tabelModel.addRow(new Object[]{
                        "#" + o.getId(),
                        FormatUtil.formatTanggalWaktu(o.getTanggal()),
                        "#" + o.getIdPelanggan(),
                        "#" + o.getIdKendaraan(),
                        "#" + o.getIdMekanik(),
                        o.getKeluhan(),
                        FormatUtil.formatRupiah(o.getBiayaJasa()),
                        FormatUtil.formatRupiah(o.getTotalBiaya()),
                        o.getStatus()});
            }
        } catch (BusinessException e) {
            tampilkanError(e);
        }
    }

    private void pasangMouse() {
        JPopupMenu menu = new JPopupMenu();
        JMenuItem lanjut = new JMenuItem("Lanjutkan status");
        lanjut.addActionListener(e -> majukanStatus());
        menu.add(lanjut);

        tabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && e.getButton() == MouseEvent.BUTTON1) {
                    int baris = tabel.rowAtPoint(e.getPoint());
                    if (baris >= 0) {
                        tampilkanRincian(data.get(baris).getId());
                    }
                }
            }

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
            JOptionPane.showMessageDialog(this, sb.toString(), "Rincian Order", JOptionPane.INFORMATION_MESSAGE);
        } catch (BusinessException e) {
            tampilkanError(e);
        }
    }

    private void majukanStatus() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            return;
        }
        try {
            orderService.lanjutkanStatus(data.get(baris).getId());
            muatData();
        } catch (BusinessException e) {
            tampilkanError(e);
        }
    }

    private void tampilkanError(BusinessException e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
    }
}
