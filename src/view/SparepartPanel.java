package view;

import exception.BusinessException;
import model.Sparepart;
import service.SparepartService;
import util.FormatUtil;
import util.UIStyle;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

/**
 * Layar Data Master Sparepart: pencarian kode/nama, tambah, ubah, hapus, dan restock.
 * Harga dapat berupa rupiah format (mis. "50000" atau "Rp 50.000").
 */
public class SparepartPanel extends AbstractMasterPanel<Sparepart> {

    private static final long serialVersionUID = 1L;

    private final SparepartService service;
    private final JTextField tfCari = new JTextField(18);
    private final JTextField tfKode = new JTextField(12);
    private final JTextField tfNama = new JTextField(20);
    private final JTextField tfHarga = new JTextField(16);
    private final JSpinner spStok = new JSpinner(new SpinnerNumberModel(0, 0, 999999, 1));
    private final JPanel formRestock = new JPanel(new GridBagLayout());
    private final JSpinner spJumlahRestock = new JSpinner(new SpinnerNumberModel(1, 1, 999999, 1));

    public SparepartPanel() {
        this(new SparepartService());
    }

    public SparepartPanel(SparepartService service) {
        this.service = service;
        bangun();
    }

    @Override
    protected String judulLayar() {
        return "Data Sparepart";
    }

    @Override
    protected String[] namaKolom() {
        return new String[]{"ID", "Kode", "Nama", "Harga", "Stok"};
    }

    @Override
    protected Object[] barisUntuk(Sparepart sp) {
        return new Object[]{
                sp.getId(),
                sp.getKode(),
                sp.getNama(),
                FormatUtil.formatRupiah(sp.getHarga()),
                sp.getStok()};
    }

    @Override
    protected void isiAreaAtas(JPanel area) {
        JButton btnCari = UIStyle.tombolUtama("Cari");
        btnCari.addActionListener(e -> cari());
        tfCari.addActionListener(e -> cari());
        JButton btnRestock = UIStyle.tombolSekunder("Restock");
        btnRestock.addActionListener(e -> restock());
        area.add(new JLabel("   Cari kode/nama:"));
        area.add(tfCari);
        area.add(btnCari);
        area.add(btnRestock);
    }

    @Override
    protected JPanel buatForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 8);
        c.anchor = GridBagConstraints.WEST;
        c.gridy = 0;
        c.gridx = 0;
        form.add(new JLabel("Kode"), c);
        c.gridx = 1;
        form.add(tfKode, c);
        c.gridx = 2;
        form.add(new JLabel("Nama"), c);
        c.gridx = 3;
        form.add(tfNama, c);
        c.gridy = 1;
        c.gridx = 0;
        form.add(new JLabel("Harga"), c);
        c.gridx = 1;
        form.add(tfHarga, c);
        c.gridx = 2;
        form.add(new JLabel("Stok"), c);
        c.gridx = 3;
        form.add(spStok, c);
        return form;
    }

    @Override
    protected void isiForm(Sparepart sp) {
        tfKode.setText(sp.getKode());
        tfNama.setText(sp.getNama());
        tfHarga.setText(FormatUtil.formatInput(sp.getHarga()));
        spStok.setValue(sp.getStok());
    }

    @Override
    protected void kosongkanForm() {
        tfKode.setText("");
        tfNama.setText("");
        tfHarga.setText("");
        spStok.setValue(0);
    }

    @Override
    protected List<Sparepart> muatData() throws BusinessException {
        return service.cari(tfCari.getText());
    }

    @Override
    protected void tambahDariForm() throws BusinessException {
        double harga = FormatUtil.parseRupiah(tfHarga.getText());
        int stok = (Integer) spStok.getValue();
        service.tambah(new Sparepart(tfKode.getText(), tfNama.getText(), harga, stok));
    }

    @Override
    protected void ubahDariForm(Sparepart terpilih) throws BusinessException {
        double harga = FormatUtil.parseRupiah(tfHarga.getText());
        int stok = (Integer) spStok.getValue();
        service.ubah(new Sparepart(terpilih.getId(), tfKode.getText(), tfNama.getText(), harga, stok));
    }

    @Override
    protected void hapusItem(Sparepart terpilih) throws BusinessException {
        service.hapus(terpilih.getId());
    }

    @Override
    protected String pesanHapus(Sparepart terpilih) {
        return "Hapus sparepart \"" + terpilih.getKode() + " - " + terpilih.getNama() + "\"?";
    }


    private void cari() {
        muatUlang();
    }

    private void restock() {
        Sparepart terpilih = terpilih();
        if (terpilih == null) {
            UIStyle.pesanPeringatan(this, "Pilih sparepart yang akan di-restock.");
            return;
        }
        spJumlahRestock.setValue(1);
        int hasil = javax.swing.JOptionPane.showConfirmDialog(this, formRestock(terpilih),
                "Restock: " + terpilih.getNama(), javax.swing.JOptionPane.OK_CANCEL_OPTION);
        if (hasil == javax.swing.JOptionPane.OK_OPTION) {
            try {
                try {
                    spJumlahRestock.commitEdit();
                } catch (java.text.ParseException e) {
                    throw new BusinessException("Jumlah restock harus berupa angka bulat.", e);
                }
                int jumlah = (Integer) spJumlahRestock.getValue();
                service.tambahStok(terpilih.getId(), jumlah);
                muatUlang();
            } catch (BusinessException e) {
                UIStyle.pesanPeringatan(this, e.getMessage());
            }
        }
    }

    private JPanel formRestock(Sparepart sp) {
        formRestock.removeAll();
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 8);
        c.anchor = GridBagConstraints.WEST;
        c.gridy = 0;
        c.gridx = 0;
        formRestock.add(new JLabel("Stok saat ini: " + sp.getStok()), c);
        c.gridy = 1;
        formRestock.add(new JLabel("Jumlah restock"), c);
        c.gridx = 1;
        formRestock.add(spJumlahRestock, c);
        return formRestock;
    }
}
