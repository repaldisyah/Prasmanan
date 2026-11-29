package warungtujuhberadik.ui;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.JOptionPane;
import warungtujuhberadik.config.Konfigurasi;
import warungtujuhberadik.model.Pengguna;
import warungtujuhberadik.model.Peran;
import warungtujuhberadik.service.AuthService;
import warungtujuhberadik.service.LaporanService;
import warungtujuhberadik.service.MenuService;
import warungtujuhberadik.service.StrukService;
import warungtujuhberadik.service.TransaksiService;

public final class LoginFrame extends JFrame {
    private final AuthService auth;
    private final MenuService menu;
    private final TransaksiService transaksi;
    private final LaporanService laporan;
    private final StrukService struk;
    private final JTextField username = new JTextField(20);
    private final JPasswordField password = new JPasswordField(20);
    private final JLabel pesan = new JLabel(" ");

    public LoginFrame(AuthService auth, MenuService menu, TransaksiService transaksi,
                      LaporanService laporan, StrukService struk) {
        this.auth = auth; this.menu = menu; this.transaksi = transaksi; this.laporan = laporan; this.struk = struk;
        setTitle(Konfigurasi.NAMA_APLIKASI); setDefaultCloseOperation(EXIT_ON_CLOSE); setSize(520, 390); setLocationRelativeTo(null);
        Gaya.input(username); Gaya.input(password);
        LatarGambarPanel root = new LatarGambarPanel(Konfigurasi.GAMBAR_SAKURA, Konfigurasi.LATAR, new java.awt.Color(255, 255, 255, 185));
        root.setLayout(new BorderLayout(12, 12)); root.setBorder(BorderFactory.createEmptyBorder(35, 55, 35, 55));
        JLabel judul = Gaya.judul("WARUNG TUJUH BERADIK"); judul.setHorizontalAlignment(JLabel.CENTER); root.add(judul, BorderLayout.NORTH);
        JPanel form = new JPanel(new GridBagLayout()); form.setOpaque(true); form.setBackground(new java.awt.Color(255, 255, 255, 225)); form.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16)); GridBagConstraints c = new GridBagConstraints(); c.insets = new Insets(8, 5, 8, 5); c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0; form.add(new JLabel("Username"), c); c.gridy++; form.add(username, c); c.gridy++; form.add(new JLabel("Password"), c); c.gridy++; form.add(password, c);
        c.gridy++; JButton masuk = Gaya.utama("Masuk"); form.add(masuk, c); c.gridy++; pesan.setForeground(Konfigurasi.MERAH_CABAI); form.add(pesan, c);
        root.add(form, BorderLayout.CENTER); setContentPane(root);
        masuk.addActionListener(e -> login()); password.addActionListener(e -> login()); getRootPane().setDefaultButton(masuk);
    }

    private void login() {
        char[] sandi = password.getPassword();
        try {
            if (username.getText().trim().isEmpty() || sandi.length == 0) { pesan.setText("Username dan password wajib diisi."); return; }
            Pengguna pengguna = auth.login(username.getText(), sandi);
            MainFrame frame = new MainFrame(pengguna, auth, menu, transaksi, laporan, struk);
            frame.setVisible(true); dispose();
        } catch (IllegalArgumentException e) {
            pesan.setText("Username atau password salah.");
        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(sandi, '\0'); password.setText("");
        }
    }
}
