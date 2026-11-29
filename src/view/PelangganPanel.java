package view;

import exception.BusinessException;
import model.Pelanggan;
import service.PelangganService;
import util.UIStyle;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

/**
 * Layar Data Master Pelanggan: pencarian nama, tambah, ubah, dan hapus.
 */
public class PelangganPanel extends AbstractMasterPanel<Pelanggan> {

    private static final long serialVersionUID = 1L;

    private final PelangganService service;
    private final JTextField tfCari = new JTextField(18);
    private final JTextField tfNama = new JTextField(20);
    private final JTextField tfNoHp = new JTextField(16);
    private final JTextField tfAlamat = new JTextField(28);

    public PelangganPanel() {
        this(new PelangganService());
    }

    // Overloading: service bisa diganti (mis. untuk pengujian)
    public PelangganPanel(PelangganService service) {
        this.service = service;
        bangun();
    }

    @Override
    protected String judulLayar() {
        return "Data Pelanggan";
    }

    @Override
    protected String[] namaKolom() {
        return new String[]{"ID", "Nama", "No. HP", "Alamat"};
    }

    @Override
    protected Object[] barisUntuk(Pelanggan p) {
        return new Object[]{p.getId(), p.getNama(), p.getNoHp(), p.getAlamat()};
    }

    @Override
    protected void isiAreaAtas(JPanel area) {
        JButton btnCari = UIStyle.tombolSekunder("Cari");
        btnCari.addActionListener(e -> cari());
        tfCari.addActionListener(e -> cari());
        area.add(new JLabel("   Cari nama:"));
        area.add(tfCari);
        area.add(btnCari);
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
        form.add(new JLabel("Nama"), c);
        c.gridx = 1;
        form.add(tfNama, c);
        c.gridx = 2;
        form.add(new JLabel("No. HP"), c);
        c.gridx = 3;
        form.add(tfNoHp, c);
        c.gridy = 1;
        c.gridx = 0;
        form.add(new JLabel("Alamat"), c);
        c.gridx = 1;
        c.gridwidth = 3;
        c.fill = GridBagConstraints.HORIZONTAL;
        form.add(tfAlamat, c);
        return form;
    }

    @Override
    protected void isiForm(Pelanggan p) {
        tfNama.setText(p.getNama());
        tfNoHp.setText(p.getNoHp());
        tfAlamat.setText(p.getAlamat());
    }

    @Override
    protected void kosongkanForm() {
        tfNama.setText("");
        tfNoHp.setText("");
        tfAlamat.setText("");
    }

    @Override
    protected List<Pelanggan> muatData() throws BusinessException {
        return service.cari(tfCari.getText());
    }

    @Override
    protected void tambahDariForm() throws BusinessException {
        service.tambah(new Pelanggan(tfNama.getText(), tfNoHp.getText(), tfAlamat.getText()));
    }

    @Override
    protected void ubahDariForm(Pelanggan terpilih) throws BusinessException {
        service.ubah(new Pelanggan(terpilih.getId(), tfNama.getText(), tfNoHp.getText(), tfAlamat.getText()));
    }

    @Override
    protected void hapusItem(Pelanggan terpilih) throws BusinessException {
        service.hapus(terpilih.getId());
    }

    @Override
    protected String pesanHapus(Pelanggan terpilih) {
        return "Hapus pelanggan \"" + terpilih.getNama() + "\"?";
    }

    private void cari() {
        muatUlang();
    }
}
