package view;

import exception.BusinessException;
import model.User;
import service.AuthService;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

/**
 * Layar Kelola User (khusus ADMIN): tambah, ubah, dan hapus pengguna.
 * Aturan akses dan validasi ada di AuthService; layar ini hanya UI.
 */
public class UserPanel extends AbstractMasterPanel<User> {

    private static final long serialVersionUID = 1L;

    private final transient AuthService service;
    private final JTextField tfUsername = new JTextField(14);
    private final JTextField tfNama = new JTextField(20);
    private final JPasswordField pfPassword = new JPasswordField(14);
    private final JComboBox<String> cbRole = new JComboBox<>(new String[]{User.ROLE_KASIR, User.ROLE_ADMIN});

    public UserPanel(AuthService service) {
        this.service = service;
        bangun();
    }

    @Override
    protected String judulLayar() {
        return "Kelola User";
    }

    @Override
    protected String[] namaKolom() {
        return new String[]{"ID", "Username", "Nama Lengkap", "Role"};
    }

    @Override
    protected Object[] barisUntuk(User u) {
        return new Object[]{u.getId(), u.getUsername(), u.getNamaLengkap(), u.getRole()};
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
        form.add(new JLabel("Username"), c);
        c.gridx = 1;
        form.add(tfUsername, c);
        c.gridx = 2;
        form.add(new JLabel("Nama lengkap"), c);
        c.gridx = 3;
        form.add(tfNama, c);
        c.gridy = 1;
        c.gridx = 0;
        form.add(new JLabel("Password"), c);
        c.gridx = 1;
        form.add(pfPassword, c);
        c.gridx = 2;
        form.add(new JLabel("Role"), c);
        c.gridx = 3;
        form.add(cbRole, c);
        c.gridy = 2;
        c.gridx = 1;
        c.gridwidth = 3;
        form.add(new JLabel("Saat mengubah, kosongkan password jika tidak ingin menggantinya."), c);
        return form;
    }

    @Override
    protected void isiForm(User u) {
        tfUsername.setText(u.getUsername());
        tfUsername.setEnabled(false);
        tfNama.setText(u.getNamaLengkap());
        pfPassword.setText("");
        cbRole.setSelectedItem(u.getRole());
    }

    @Override
    protected void kosongkanForm() {
        tfUsername.setText("");
        tfUsername.setEnabled(true);
        tfNama.setText("");
        pfPassword.setText("");
        cbRole.setSelectedItem(User.ROLE_KASIR);
    }

    @Override
    protected List<User> muatData() throws BusinessException {
        return service.getAllUsers();
    }

    @Override
    protected void tambahDariForm() throws BusinessException {
        service.register(tfUsername.getText(), new String(pfPassword.getPassword()),
                tfNama.getText(), (String) cbRole.getSelectedItem());
    }

    @Override
    protected void ubahDariForm(User terpilih) throws BusinessException {
        service.ubahUser(terpilih.getId(), tfNama.getText(),
                (String) cbRole.getSelectedItem(), new String(pfPassword.getPassword()));
    }

    @Override
    protected void hapusItem(User terpilih) throws BusinessException {
        service.hapusUser(terpilih.getId());
    }

    @Override
    protected String pesanHapus(User terpilih) {
        return "Hapus pengguna \"" + terpilih.getUsername() + "\"?";
    }
}
