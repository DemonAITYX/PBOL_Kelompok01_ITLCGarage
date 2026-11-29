package view;

import exception.BusinessException;
import model.Kendaraan;
import model.Pelanggan;
import service.KendaraanService;
import service.PelangganService;
import util.UIStyle;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

/**
 * Layar Data Master Kendaraan: tiap kendaraan dimiliki satu pelanggan.
 */
public class KendaraanPanel extends AbstractMasterPanel<Kendaraan> {

    private static final long serialVersionUID = 1L;

    private final KendaraanService kendaraanService;
    private final PelangganService pelangganService;
    private final JComboBox<Pelanggan> cbPemilik = new JComboBox<>();
    private final JTextField tfNoPolisi = new JTextField(12);
    private final JTextField tfMerk = new JTextField(12);
    private final JTextField tfTipe = new JTextField(12);
    private final JTextField tfTahun = new JTextField(6);

    public KendaraanPanel() {
        this(new KendaraanService(), new PelangganService());
    }

    // Overloading: service bisa diganti (mis. untuk pengujian)
    public KendaraanPanel(KendaraanService kendaraanService, PelangganService pelangganService) {
        this.kendaraanService = kendaraanService;
        this.pelangganService = pelangganService;
        cbPemilik.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                Object tampil = value instanceof Pelanggan ? ((Pelanggan) value).getDisplayName() : value;
                return super.getListCellRendererComponent(list, tampil, index, selected, focus);
            }
        });
        muatPelanggan();
        bangun();
    }

    private void muatPelanggan() {
        cbPemilik.removeAllItems();
        try {
            for (Pelanggan p : pelangganService.getAll()) {
                cbPemilik.addItem(p);
            }
        } catch (BusinessException e) {
            UIStyle.pesanPeringatan(this, e.getMessage());
        }
    }

    @Override
    protected String judulLayar() {
        return "Data Kendaraan";
    }

    @Override
    protected String[] namaKolom() {
        return new String[]{"ID", "Pemilik", "No. Polisi", "Merk", "Tipe", "Tahun"};
    }

    @Override
    protected Object[] barisUntuk(Kendaraan k) {
        return new Object[]{k.getId(), k.getNamaPelanggan(), k.getNoPolisi(), k.getMerk(), k.getTipe(),
                k.getTahun() == 0 ? "-" : String.valueOf(k.getTahun())};
    }

    @Override
    protected JPanel buatForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 8);
        c.anchor = GridBagConstraints.WEST;
        tambah(form, c, 0, 0, "Pemilik", cbPemilik);
        tambah(form, c, 0, 2, "No. Polisi", tfNoPolisi);
        tambah(form, c, 1, 0, "Merk", tfMerk);
        tambah(form, c, 1, 2, "Tipe", tfTipe);
        tambah(form, c, 2, 0, "Tahun", tfTahun);
        return form;
    }

    private void tambah(JPanel form, GridBagConstraints c, int baris, int kolom, String label, Component input) {
        c.gridy = baris;
        c.gridx = kolom;
        form.add(new JLabel(label), c);
        c.gridx = kolom + 1;
        form.add(input, c);
    }

    @Override
    protected void isiForm(Kendaraan k) {
        for (int i = 0; i < cbPemilik.getItemCount(); i++) {
            if (cbPemilik.getItemAt(i).getId() == k.getIdPelanggan()) {
                cbPemilik.setSelectedIndex(i);
                break;
            }
        }
        tfNoPolisi.setText(k.getNoPolisi());
        tfMerk.setText(k.getMerk());
        tfTipe.setText(k.getTipe());
        tfTahun.setText(k.getTahun() == 0 ? "" : String.valueOf(k.getTahun()));
    }

    @Override
    protected void kosongkanForm() {
        tfNoPolisi.setText("");
        tfMerk.setText("");
        tfTipe.setText("");
        tfTahun.setText("");
    }

    @Override
    protected List<Kendaraan> muatData() throws BusinessException {
        return kendaraanService.getAll();
    }

    @Override
    protected void tambahDariForm() throws BusinessException {
        kendaraanService.tambah(dariForm(0));
    }

    @Override
    protected void ubahDariForm(Kendaraan terpilih) throws BusinessException {
        kendaraanService.ubah(dariForm(terpilih.getId()));
    }

    @Override
    protected void hapusItem(Kendaraan terpilih) throws BusinessException {
        kendaraanService.hapus(terpilih.getId());
    }

    @Override
    protected String pesanHapus(Kendaraan terpilih) {
        return "Hapus kendaraan " + terpilih.getNoPolisi() + "?";
    }

    private Kendaraan dariForm(int id) throws BusinessException {
        Pelanggan pemilik = (Pelanggan) cbPemilik.getSelectedItem();
        int tahun = 0;
        String teksTahun = tfTahun.getText().trim();
        if (!teksTahun.isEmpty()) {
            try {
                tahun = Integer.parseInt(teksTahun);
            } catch (NumberFormatException e) {
                throw new BusinessException("Tahun harus berupa angka.", e);
            }
        }
        Kendaraan k = new Kendaraan(pemilik == null ? 0 : pemilik.getId(), tfNoPolisi.getText(),
                tfMerk.getText(), tfTipe.getText(), tahun);
        k.setId(id);
        return k;
    }
}
