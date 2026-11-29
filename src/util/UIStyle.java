package util;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

/**
 * Tema dan helper tampilan bersama untuk seluruh layar Swing.
 * Kelas utilitas, tidak untuk di-instansiasi.
 */
public final class UIStyle {

    public static final Color PRIMARY = new Color(0x1F2A44);
    public static final Color ACCENT = new Color(0xF28C28);
    public static final Color BACKGROUND = new Color(0xF4F6F9);
    public static final Color SURFACE = Color.WHITE;
    public static final Color TEXT = new Color(0x1E293B);
    public static final Color MUTED = new Color(0x64748B);
    public static final Color DANGER = new Color(0xC0392B);
    public static final Color SUCCESS = new Color(0x2E8B57);
    public static final Color BORDER = new Color(0xD5DBE3);

    /** Font fisik lebih akurat ukurannya daripada font logis "SansSerif"; dipakai bila tersedia. */
    private static final String KELUARGA_FONT = pilihKeluargaFont();

    public static final Font FONT_BASE = new Font(KELUARGA_FONT, Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font(KELUARGA_FONT, Font.BOLD, 13);
    public static final Font FONT_TITLE = new Font(KELUARGA_FONT, Font.BOLD, 20);
    public static final Font FONT_BIG_NUMBER = new Font(KELUARGA_FONT, Font.BOLD, 26);

    private UIStyle() {
    }

    private static String pilihKeluargaFont() {
        java.util.Set<String> tersedia = new java.util.HashSet<>(java.util.Arrays.asList(
                java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String kandidat : new String[]{"Segoe UI", "Helvetica Neue", "DejaVu Sans"}) {
            if (tersedia.contains(kandidat)) {
                return kandidat;
            }
        }
        return Font.SANS_SERIF;
    }

    /** Dipanggil sekali sebelum membuat jendela. Memakai tema lintas-platform agar warna tombol konsisten. */
    public static void terapkanTema() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // Tema bawaan tetap berfungsi; hanya tampilan yang berbeda
        }
        for (String key : new String[]{"Label.font", "Button.font", "TextField.font", "ComboBox.font",
                "Table.font", "TextArea.font", "Menu.font", "MenuItem.font", "Spinner.font"}) {
            UIManager.put(key, FONT_BASE);
        }
        UIManager.put("TableHeader.font", FONT_BOLD);
    }

    public static JLabel judul(String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(FONT_TITLE);
        label.setForeground(PRIMARY);
        return label;
    }

    public static JButton tombolUtama(String teks) {
        return tombol(teks, ACCENT, Color.WHITE);
    }

    public static JButton tombolSekunder(String teks) {
        return tombol(teks, new Color(0xE2E8F0), TEXT);
    }

    public static JButton tombolBahaya(String teks) {
        return tombol(teks, DANGER, Color.WHITE);
    }

    private static JButton tombol(String teks, Color latar, Color huruf) {
        JButton b = new JButton(teks);
        b.setFont(FONT_BOLD);
        b.setBackground(latar);
        b.setForeground(huruf);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        return b;
    }

    public static void stylisTabel(JTable tabel) {
        tabel.setRowHeight(26);
        tabel.setGridColor(BORDER);
        tabel.setSelectionBackground(new Color(0xFDE7CC));
        tabel.setSelectionForeground(TEXT);
        tabel.setFillsViewportHeight(true);
        JTableHeader header = tabel.getTableHeader();
        header.setBackground(PRIMARY);
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);
    }

    public static Border paddingPanel() {
        return BorderFactory.createEmptyBorder(16, 16, 16, 16);
    }

    /** Kartu ringkasan angka untuk dashboard: judul kecil di atas, angka besar di bawah. */
    public static JPanel kartuStatistik(String judulKartu, JLabel nilai, Color aksen) {
        JPanel kartu = new JPanel(new BorderLayout(0, 6));
        kartu.setBackground(SURFACE);
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, aksen),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createEmptyBorder(12, 14, 12, 14))));
        JLabel lblJudul = new JLabel(judulKartu);
        lblJudul.setForeground(MUTED);
        nilai.setFont(FONT_BIG_NUMBER);
        nilai.setForeground(TEXT);
        kartu.add(lblJudul, BorderLayout.NORTH);
        kartu.add(nilai, BorderLayout.CENTER);
        return kartu;
    }

    public static void pesanInfo(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void pesanPeringatan(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    /** @return true jika pengguna memilih Ya */
    public static boolean konfirmasi(Component induk, String pesan) {
        return JOptionPane.showConfirmDialog(induk, pesan, "Konfirmasi",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }
}
