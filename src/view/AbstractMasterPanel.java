package view;

import exception.BusinessException;
import model.AbstractEntity;
import util.UIStyle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Kerangka layar Data Master (tabel + form + tombol CRUD). Kelas abstrak: subclass hanya
 * mendefinisikan kolom, isi form, dan operasi service-nya (polymorphism / template method).
 * Hanya UI dan event; tidak ada SQL.
 *
 * <p>Subclass WAJIB memanggil {@link #bangun()} di akhir konstruktornya, setelah semua
 * field komponen form dibuat.
 *
 * @param <T> tipe entity yang ditampilkan
 */
public abstract class AbstractMasterPanel<T extends AbstractEntity> extends JPanel {

    private static final long serialVersionUID = 1L;

    private final DefaultTableModel tabelModel;
    private final JTable tabel;
    private final List<T> data = new ArrayList<>();
    private final JPanel areaAtas = new JPanel(new FlowLayout(FlowLayout.LEFT));

    protected AbstractMasterPanel() {
        tabelModel = new DefaultTableModel(new Object[0][0], new Object[0]) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabel = new JTable(tabelModel);
    }

    // ----- Hook untuk subclass -----

    protected abstract String judulLayar();

    protected abstract String[] namaKolom();

    protected abstract Object[] barisUntuk(T item);

    /** Form input yang dibuat subclass. */
    protected abstract JPanel buatForm();

    protected abstract void isiForm(T item);

    protected abstract void kosongkanForm();

    protected abstract List<T> muatData() throws BusinessException;

    protected abstract void tambahDariForm() throws BusinessException;

    protected abstract void ubahDariForm(T terpilih) throws BusinessException;

    protected abstract void hapusItem(T terpilih) throws BusinessException;

    /** Teks konfirmasi sebelum menghapus. */
    protected abstract String pesanHapus(T terpilih);

    /** Komponen tambahan di bagian atas (mis. kolom pencarian). Opsional. */
    protected void isiAreaAtas(JPanel area) {
    }

    // ----- Kerangka -----

    /** Menyusun layout dan memuat data awal. Dipanggil subclass di akhir konstruktor. */
    protected final void bangun() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UIStyle.BACKGROUND);
        setBorder(UIStyle.paddingPanel());

        tabelModel.setColumnIdentifiers(namaKolom());
        UIStyle.stylisTabel(tabel);
        String[] kolom = namaKolom();
        if (kolom.length > 0 && "ID".equals(kolom[0])) {
            tabel.getColumnModel().getColumn(0).setMaxWidth(60);
        }
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                T dipilih = terpilih();
                if (dipilih != null) {
                    isiForm(dipilih);
                }
            }
        });
        pasangMouse();

        areaAtas.setOpaque(false);
        areaAtas.add(UIStyle.judul(judulLayar()));
        isiAreaAtas(areaAtas);

        JPanel form = buatForm();
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tombol.setOpaque(false);
        JButton btnTambah = UIStyle.tombolUtama("Tambah");
        JButton btnUbah = UIStyle.tombolSekunder("Ubah");
        JButton btnHapus = UIStyle.tombolBahaya("Hapus");
        JButton btnBersih = UIStyle.tombolSekunder("Bersihkan");
        btnTambah.addActionListener(e -> aksiTambah());
        btnUbah.addActionListener(e -> aksiUbah());
        btnHapus.addActionListener(e -> aksiHapus());
        btnBersih.addActionListener(e -> bersihkan());
        tombol.add(btnTambah);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnBersih);

        JPanel bawah = new JPanel(new BorderLayout(0, 10));
        bawah.setBackground(UIStyle.SURFACE);
        bawah.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.BORDER),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        JPanel formKiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        formKiri.setOpaque(false);
        formKiri.add(form);
        bawah.add(formKiri, BorderLayout.CENTER);
        bawah.add(tombol, BorderLayout.SOUTH);

        add(areaAtas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);
        muatUlang();
    }

    /** Memuat ulang tabel dari service. */
    public final void muatUlang() {
        try {
            tampilkan(muatData());
        } catch (BusinessException e) {
            UIStyle.pesanPeringatan(this, e.getMessage());
        }
    }

    /** Mengisi tabel dengan daftar tertentu (mis. hasil pencarian). */
    protected final void tampilkan(List<T> daftar) {
        data.clear();
        data.addAll(daftar);
        tabelModel.setRowCount(0);
        for (T item : daftar) {
            tabelModel.addRow(barisUntuk(item));
        }
    }

    protected final T terpilih() {
        int baris = tabel.getSelectedRow();
        return baris >= 0 && baris < data.size() ? data.get(baris) : null;
    }

    private void bersihkan() {
        tabel.clearSelection();
        kosongkanForm();
    }

    private void aksiTambah() {
        try {
            tambahDariForm();
            bersihkan();
            muatUlang();
        } catch (BusinessException e) {
            UIStyle.pesanPeringatan(this, e.getMessage());
        }
    }

    private void aksiUbah() {
        T dipilih = terpilih();
        if (dipilih == null) {
            UIStyle.pesanPeringatan(this, "Pilih baris yang akan diubah terlebih dahulu.");
            return;
        }
        try {
            ubahDariForm(dipilih);
            bersihkan();
            muatUlang();
        } catch (BusinessException e) {
            UIStyle.pesanPeringatan(this, e.getMessage());
        }
    }

    private void aksiHapus() {
        T dipilih = terpilih();
        if (dipilih == null) {
            UIStyle.pesanPeringatan(this, "Pilih baris yang akan dihapus terlebih dahulu.");
            return;
        }
        if (!UIStyle.konfirmasi(this, pesanHapus(dipilih))) {
            return;
        }
        try {
            hapusItem(dipilih);
            bersihkan();
            muatUlang();
        } catch (BusinessException e) {
            UIStyle.pesanPeringatan(this, e.getMessage());
        }
    }

    /** Klik kanan pada baris menampilkan menu Ubah/Hapus (JPopupMenu + MouseAdapter). */
    private void pasangMouse() {
        JPopupMenu menu = new JPopupMenu();
        JMenuItem miUbah = new JMenuItem("Ubah");
        JMenuItem miHapus = new JMenuItem("Hapus");
        miUbah.addActionListener(e -> aksiUbah());
        miHapus.addActionListener(e -> aksiHapus());
        menu.add(miUbah);
        menu.add(miHapus);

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
}
