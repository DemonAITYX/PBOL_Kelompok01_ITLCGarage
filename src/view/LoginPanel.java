package view;

import exception.BusinessException;
import model.User;
import service.AuthService;
import util.UIStyle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Arrays;
import java.util.function.Consumer;

/**
 * Layar Login. Memanggil AuthService; pesan kesalahan ditampilkan di dalam form
 * (bukan dialog) agar alurnya ringan. Hanya UI dan event.
 */
public class LoginPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final transient AuthService authService;
    private final transient Consumer<User> saatBerhasil;
    private final JTextField tfUsername = new JTextField(18);
    private final JPasswordField pfPassword = new JPasswordField(18);
    private final JLabel lblPesan = new JLabel(" ", SwingConstants.CENTER);
    private final JButton btnMasuk = UIStyle.tombolUtama("Masuk");

    /**
     * @param saatBerhasil dipanggil dengan user yang login (mis. untuk berpindah ke layar utama)
     */
    public LoginPanel(AuthService authService, Consumer<User> saatBerhasil) {
        this.authService = authService;
        this.saatBerhasil = saatBerhasil;

        setLayout(new GridBagLayout());
        setBackground(UIStyle.PRIMARY);
        add(buatKartu());

        btnMasuk.addActionListener(e -> masuk());
        pfPassword.addActionListener(e -> masuk()); // tombol Enter
        tfUsername.addActionListener(e -> pfPassword.requestFocusInWindow());
    }

    private JPanel buatKartu() {
        JPanel kartu = new JPanel(new GridBagLayout());
        kartu.setBackground(UIStyle.SURFACE);
        kartu.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 0, 6, 0);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0;
        c.weightx = 1;

        JLabel judul = UIStyle.judul("ITLC Garage");
        judul.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel sub = new JLabel("Sistem Manajemen Bengkel Servis Motor", SwingConstants.CENTER);
        sub.setForeground(UIStyle.MUTED);

        lblPesan.setForeground(UIStyle.DANGER);

        c.gridy = 0;
        kartu.add(judul, c);
        c.gridy = 1;
        kartu.add(sub, c);
        c.gridy = 2;
        c.insets = new Insets(18, 0, 2, 0);
        kartu.add(new JLabel("Username"), c);
        c.gridy = 3;
        c.insets = new Insets(2, 0, 6, 0);
        kartu.add(tfUsername, c);
        c.gridy = 4;
        kartu.add(new JLabel("Password"), c);
        c.gridy = 5;
        kartu.add(pfPassword, c);
        c.gridy = 6;
        c.insets = new Insets(6, 0, 6, 0);
        kartu.add(lblPesan, c);
        c.gridy = 7;
        kartu.add(btnMasuk, c);
        return kartu;
    }

    /** Dipanggil MainFrame saat layar login ditampilkan lagi (mis. setelah logout). */
    public void reset() {
        tfUsername.setText("");
        pfPassword.setText("");
        lblPesan.setText(" ");
        tfUsername.requestFocusInWindow();
    }

    private void masuk() {
        lblPesan.setForeground(UIStyle.DANGER);
        lblPesan.setText(" ");
        char[] sandi = pfPassword.getPassword();
        try {
            User user = authService.login(tfUsername.getText(), new String(sandi));
            pfPassword.setText("");
            saatBerhasil.accept(user);
        } catch (BusinessException e) {
            lblPesan.setText(e.getMessage());
            pfPassword.setText("");
            pfPassword.requestFocusInWindow();
        } finally {
            Arrays.fill(sandi, '\0');
        }
    }

    /** Hanya untuk pengujian: menekan tombol Masuk tanpa interaksi pengguna. */
    void tekanMasuk(String username, String password) {
        tfUsername.setText(username);
        pfPassword.setText(password);
        btnMasuk.doClick();
    }

    String pesanSaatIni() {
        return lblPesan.getText();
    }
}
