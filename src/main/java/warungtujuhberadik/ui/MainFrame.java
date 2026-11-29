package warungtujuhberadik.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import warungtujuhberadik.config.Konfigurasi;
import warungtujuhberadik.model.Pengguna;
import warungtujuhberadik.model.Peran;
import warungtujuhberadik.service.AuthService;
import warungtujuhberadik.service.LaporanService;
import warungtujuhberadik.service.MenuService;
import warungtujuhberadik.service.StrukService;
import warungtujuhberadik.service.TransaksiService;

public final class MainFrame extends JFrame {
    private final Pengguna pengguna; private final AuthService auth; private final MenuService menu;
    private final TransaksiService transaksi; private final LaporanService laporan; private final StrukService struk;
    private final CardLayout kartu = new CardLayout(); private final JPanel konten = new JPanel(kartu);
    private JPanel sidebar = new JPanel();
    public MainFrame(Pengguna pengguna, AuthService auth, MenuService menu, TransaksiService transaksi,
                     LaporanService laporan, StrukService struk) {
        this.pengguna = pengguna; this.auth = auth; this.menu = menu; this.transaksi = transaksi; this.laporan = laporan; this.struk = struk;
        setTitle(Konfigurasi.NAMA_APLIKASI); setDefaultCloseOperation(EXIT_ON_CLOSE); setSize(Konfigurasi.LEBAR_JENDELA, Konfigurasi.TINGGI_JENDELA);
        setMinimumSize(new Dimension(Konfigurasi.LEBAR_MINIMUM, Konfigurasi.TINGGI_MINIMUM)); setLocationRelativeTo(null);
        setLayout(new BorderLayout()); add(header(), BorderLayout.NORTH); add(sidebar(), BorderLayout.WEST); buatHalaman();
        getContentPane().setBackground(Konfigurasi.LATAR);
    }
    private JPanel header() {
        JPanel p = new LatarGambarPanel(Konfigurasi.GAMBAR_DASHBOARD,
                Konfigurasi.SAKURA_FALLBACK, Konfigurasi.SAKURA_LAPISAN, true);
        p.setLayout(new BorderLayout(12, 8));
        p.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        JLabel title = new JLabel(Konfigurasi.NAMA_APLIKASI);
        title.setForeground(Konfigurasi.SAKURA_TEKS);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16));
        p.add(title, BorderLayout.WEST);
        JPanel kanan = new JPanel();
        kanan.setOpaque(false);
        JLabel user = new JLabel(pengguna.getNama() + " - " + pengguna.getDeskripsiPeran());
        user.setForeground(Konfigurasi.SAKURA_TEKS);
        kanan.add(user);
        JButton keluar = Gaya.sekunder("Keluar");
        keluar.addActionListener(e -> logout());
        kanan.add(keluar);
        p.add(kanan, BorderLayout.EAST);
        return p;
    }
    private JPanel sidebar() {
        sidebar = new LatarGambarPanel(
                Konfigurasi.GAMBAR_SIDEBAR,
                Konfigurasi.SIDEBAR_FALLBACK,
                Konfigurasi.SIDEBAR_LAPISAN);
        sidebar.setLayout(new javax.swing.BoxLayout(sidebar, javax.swing.BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));

        if (pengguna.getPeran() == Peran.ADMIN) tambahNavigasi("Beranda", "DASHBOARD");
        tambahNavigasi("Transaksi", "TRANSAKSI");
        tambahNavigasi("Riwayat", "RIWAYAT");
        tambahNavigasi("Daftar Menu", "MENU");
        if (pengguna.getPeran() == Peran.ADMIN) tambahNavigasi("Laporan", "LAPORAN");
        sidebar.setPreferredSize(new Dimension(190, 0));
        return sidebar;
    }

    private void tambahNavigasi(String teks, String nama) {
        JButton b = Gaya.tombol(teks, Konfigurasi.SIDEBAR_TOMBOL, Konfigurasi.SIDEBAR_TEKS);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 13));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Konfigurasi.SIDEBAR_BORDER),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        b.setAlignmentX(0.5f);
        b.setPreferredSize(new Dimension(166, 42));
        b.setMaximumSize(new Dimension(170, 44));
        b.addActionListener(e -> kartu.show(konten, nama));
        sidebar.add(b);
        sidebar.add(javax.swing.Box.createVerticalStrut(8));
    }
    private void buatHalaman() { if (pengguna.getPeran()==Peran.ADMIN) konten.add(new DashboardPanel(pengguna, laporan), "DASHBOARD"); konten.add(new TransaksiPanel(pengguna, menu, transaksi, struk), "TRANSAKSI"); konten.add(new RiwayatPanel(pengguna, transaksi, auth, struk), "RIWAYAT"); konten.add(new MenuPanel(pengguna, menu), "MENU"); if (pengguna.getPeran()==Peran.ADMIN) konten.add(new LaporanPanel(pengguna, laporan, auth), "LAPORAN"); JPanel latar = new JPanel(new BorderLayout()); latar.setBackground(Konfigurasi.LATAR); latar.add(konten, BorderLayout.CENTER); add(latar, BorderLayout.CENTER); kartu.show(konten, pengguna.getPeran()==Peran.ADMIN ? "DASHBOARD" : "TRANSAKSI"); }
    private void logout() { dispose(); new LoginFrame(auth, menu, transaksi, laporan, struk).setVisible(true); }
}
