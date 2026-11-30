package view;

import exception.BusinessException;
import model.Mekanik;
import service.MekanikService;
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
 * Layar Data Master Mekanik: pencarian nama, tambah, ubah, dan hapus.
 */
public class MekanikPanel extends AbstractMasterPanel<Mekanik> {

    private static final long serialVersionUID = 1L;

    private final MekanikService service;
    private final JTextField tfCari = new JTextField(18);
    private final JTextField tfNama = new JTextField(20);
    private final JTextField tfNoHp = new JTextField(16);
    private final JTextField tfSpesialisasi = new JTextField(20);

    public MekanikPanel() {
        this(new MekanikService());
    }

    public MekanikPanel(MekanikService service) {
        this.service = service;
        bangun();
    }

    @Override
    protected String judulLayar() {
        return "Data Mekanik";
    }

    @Override
    protected String[] namaKolom() {
        return new String[]{"ID", "Nama", "No. HP", "Spesialisasi"};
    }

    @Override
    protected Object[] barisUntuk(Mekanik m) {
        return new Object[]{m.getId(), m.getNama(), m.getNoHp(), m.getSpesialisasi()};
    }

    @Override
    protected void isiAreaAtas(JPanel area) {
        JButton btnCari = UIStyle.tombolUtama("Cari");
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
        form.add(new JLabel("Spesialisasi"), c);
        c.gridx = 1;
        c.gridwidth = 3;
        c.fill = GridBagConstraints.HORIZONTAL;
        form.add(tfSpesialisasi, c);
        return form;
    }

    @Override
    protected void isiForm(Mekanik m) {
        tfNama.setText(m.getNama());
        tfNoHp.setText(m.getNoHp());
        tfSpesialisasi.setText(m.getSpesialisasi());
    }

    @Override
    protected void kosongkanForm() {
        tfNama.setText("");
        tfNoHp.setText("");
        tfSpesialisasi.setText("");
    }

    @Override
    protected List<Mekanik> muatData() throws BusinessException {
        return service.cari(tfCari.getText());
    }

    @Override
    protected void tambahDariForm() throws BusinessException {
        service.tambah(new Mekanik(tfNama.getText(), tfNoHp.getText(), tfSpesialisasi.getText()));
    }

    @Override
    protected void ubahDariForm(Mekanik terpilih) throws BusinessException {
        service.ubah(new Mekanik(terpilih.getId(), tfNama.getText(), tfNoHp.getText(), tfSpesialisasi.getText()));
    }

    @Override
    protected void hapusItem(Mekanik terpilih) throws BusinessException {
        service.hapus(terpilih.getId());
    }

    @Override
    protected String pesanHapus(Mekanik terpilih) {
        return "Hapus mekanik \"" + terpilih.getNama() + "\"?";
    }

    private void cari() {
        muatUlang();
    }
}
