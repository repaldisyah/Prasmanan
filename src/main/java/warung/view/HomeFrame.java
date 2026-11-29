package warung.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import warung.config.PaletWarna;
import warung.model.User;
import warung.service.AuthService;
import warung.util.Database;

public class HomeFrame extends JFrame {
    private static final String ROLE_KASIR = "Kasir";
    private static final String ROLE_PEMILIK = "Pemilik";

    private final CardLayout mainCards = new CardLayout();
    private final JPanel mainContent = new JPanel(mainCards);
    private final PanelKayu sidebar = new PanelKayu();
    private JButton activeNavButton;
    private JLabel judulHalaman;
    private BufferedImage gambarLempengKayu;
    private final AuthService authService = new AuthService(new Database());

    public HomeFrame() {
        super("Warung Tujuh Beradik");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1366, 768);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(buatHalamanLogin(), BorderLayout.CENTER);
    }

    private JPanel buatHalamanLogin() {
        JPanel halaman = new JPanel(new BorderLayout());
        halaman.setBackground(PaletWarna.PUTIH);

        PanelKayu identitas = new PanelKayu();
        identitas.setLayout(new BoxLayout(identitas, BoxLayout.Y_AXIS));
        identitas.setBackgroundImage(muatGambar("gambar sidebar.jpeg"));
        identitas.setPreferredSize(new Dimension(520, 768));
        identitas.setBorder(BorderFactory.createEmptyBorder(90, 72, 70, 72));

        JLabel labelAtas = buatLabel("WARUNG PRASMANAN", 12, true, PaletWarna.EMAS);
        labelAtas.setAlignmentX(Component.LEFT_ALIGNMENT);
        identitas.add(labelAtas);
        identitas.add(Box.createVerticalStrut(18));

        JLabel namaWarung = buatLabel("<html>Tujuh<br>Beradik</html>", 30, true, PaletWarna.PUTIH);
        namaWarung.setAlignmentX(Component.LEFT_ALIGNMENT);
        identitas.add(namaWarung);
        identitas.add(Box.createVerticalStrut(22));

        JLabel deskripsi = buatLabel(
                "<html><div style='line-height:170%'>Sistem informasi penjualan<br>"
                        + "prasmanan yang bersih, cepat,<br>"
                        + "dan mudah digunakan.</div></html>",
                14, false, PaletWarna.PUTIH);
        deskripsi.setAlignmentX(Component.LEFT_ALIGNMENT);
        identitas.add(deskripsi);
        identitas.add(Box.createVerticalGlue());

        JLabel sambutan = buatLabel("Selamat datang kembali", 13, false, PaletWarna.EMAS);
        sambutan.setAlignmentX(Component.LEFT_ALIGNMENT);
        identitas.add(sambutan);

        JPanel formArea = new JPanel(new GridBagLayout());
        formArea.setBackground(PaletWarna.LATAR_AREA);
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(PaletWarna.PUTIH);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PaletWarna.BORDER),
                BorderFactory.createEmptyBorder(38, 42, 34, 42)));
        form.setPreferredSize(new Dimension(430, 460));

        JLabel judul = buatLabel("Masuk ke Sistem", 24, true, PaletWarna.TEKS_UTAMA);
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel subjudul = buatLabel("Gunakan akun Kasir atau Pemilik", 13, false,
                PaletWarna.TEKS_SEKUNDER);
        subjudul.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel labelUser = buatLabel("Username", 12, true, PaletWarna.TEKS_UTAMA);
        labelUser.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextField username = inputText();

        JLabel labelPassword = buatLabel("Password", 12, true, PaletWarna.TEKS_UTAMA);
        labelPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPasswordField password = new JPasswordField();
        password.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        password.setPreferredSize(new Dimension(340, 44));
        password.setFont(new Font("Arial", Font.PLAIN, 14));
        password.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PaletWarna.BORDER),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));

        JLabel pesanError = buatLabel(" ", 12, false, PaletWarna.MERAH_CABAI);
        pesanError.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton login = new JButton("Login");
        login.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        login.setPreferredSize(new Dimension(340, 44));
        login.setFont(new Font("Arial", Font.BOLD, 14));
        login.setForeground(PaletWarna.PUTIH);
        login.setBackground(PaletWarna.MERAH_CABAI);
        login.setBorderPainted(false);
        login.setFocusPainted(false);
        login.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel bantuan = buatLabel(
                "<html><b>Akun demo</b><br>kasir / kasir123 &nbsp; &nbsp;|&nbsp;&nbsp; admin / admin123</html>",
                11, false, PaletWarna.TEKS_SEKUNDER);
        bantuan.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(judul);
        form.add(Box.createVerticalStrut(6));
        form.add(subjudul);
        form.add(Box.createVerticalStrut(28));
        form.add(labelUser);
        form.add(Box.createVerticalStrut(7));
        form.add(username);
        form.add(Box.createVerticalStrut(16));
        form.add(labelPassword);
        form.add(Box.createVerticalStrut(7));
        form.add(password);
        form.add(Box.createVerticalStrut(8));
        form.add(pesanError);
        form.add(Box.createVerticalStrut(12));
        form.add(login);
        form.add(Box.createVerticalStrut(18));
        form.add(bantuan);

        Runnable prosesLogin = () -> {
            String user = username.getText().trim();
            char[] sandi = password.getPassword();
            try {
                if (user.isEmpty() || sandi.length == 0) {
                    pesanError.setText("Username dan password wajib diisi.");
                    return;
                }

                User akun = authService.autentikasi(user, sandi);
                if (akun == null) {
                    pesanError.setText("Username atau password salah.");
                    return;
                }

                String role = "ADMIN".equals(akun.getRole()) ? ROLE_PEMILIK : ROLE_KASIR;
                bukaAplikasi(role);
            } catch (java.sql.SQLException exception) {
                pesanError.setText("Gagal memeriksa akun: " + exception.getMessage());
            } finally {
                java.util.Arrays.fill(sandi, '\0');
                password.setText("");
            }
        };

        login.addActionListener((ActionEvent event) -> prosesLogin.run());
        password.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent event) {
                if (event.getKeyCode() == KeyEvent.VK_ENTER) {
                    prosesLogin.run();
                }
            }
        });

        formArea.add(form, new GridBagConstraints());
        halaman.add(identitas, BorderLayout.WEST);
        halaman.add(formArea, BorderLayout.CENTER);
        return halaman;
    }

    private JTextField inputText() {
        JTextField field = new JTextField();
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        field.setPreferredSize(new Dimension(340, 44));
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PaletWarna.BORDER),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        return field;
    }

    private JLabel buatLabel(String text, int size, boolean bold, java.awt.Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", bold ? Font.BOLD : Font.PLAIN, size));
        label.setForeground(color);
        return label;
    }

    private void bukaAplikasi(String role) {
        getContentPane().removeAll();
        setLayout(new BorderLayout());

        sidebar.removeAll();
        sidebar.setBackgroundImage(muatGambar("gambar sidebar.jpeg"));
        activeNavButton = null;
        sidebar.setPreferredSize(new Dimension(220, 768));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 14, 18, 14));

        JPanel brand = new JPanel(new BorderLayout(8, 0));
        brand.setOpaque(false);
        brand.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));
        brand.setPreferredSize(new Dimension(192, 74));
        brand.setOpaque(true);
        brand.setBackground(PaletWarna.KAYU_GELAP);
        brand.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, PaletWarna.EMAS),
                BorderFactory.createEmptyBorder(0, 8, 8, 4)));
        JLabel brandText = buatLabel(
                "<html><font size='2' color='#E9B949'>RUMAH MAKAN</font><br>"
                        + "<b>Tujuh Beradik</b></html>",
                15, true, PaletWarna.PUTIH);
        brand.add(brandText, BorderLayout.CENTER);
        brand.add(new HiasanBunga(), BorderLayout.EAST);
        sidebar.add(brand);

        JPanel pemisahEmas = new JPanel();
        pemisahEmas.setBackground(PaletWarna.EMAS);
        pemisahEmas.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));
        pemisahEmas.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(pemisahEmas);
        sidebar.add(Box.createVerticalStrut(18));

        if (ROLE_PEMILIK.equals(role)) {
            tambahMenuSidebar("Dashboard", "DASHBOARD");
            tambahMenuSidebar("Transaksi", "TRANSAKSI");
            tambahMenuSidebar("Menu", "MENU");
            tambahMenuSidebar("Riwayat", "RIWAYAT");
            tambahMenuSidebar("Stok Prasmanan", "STOK");
            tambahMenuSidebar("Laporan", "LAPORAN");
        } else {
            tambahMenuSidebar("Transaksi", "TRANSAKSI");
            tambahMenuSidebar("Menu", "MENU");
            tambahMenuSidebar("Riwayat", "RIWAYAT");
        }

        sidebar.add(Box.createVerticalGlue());

        JButton logout = tombolSidebar("Keluar");
        logout.putClientProperty("logout", Boolean.TRUE);
        logout.setForeground(PaletWarna.PUTIH);
        logout.addActionListener(event -> bukaLoginKembali());
        sidebar.add(logout);

        mainContent.setOpaque(false);
        mainContent.removeAll();
        mainContent.add(buatHalamanDashboard(role), "DASHBOARD");
        mainContent.add(buatHalamanTransaksi(), "TRANSAKSI");
        mainContent.add(buatHalamanMenu(role), "MENU");
        mainContent.add(buatHalamanRiwayat(), "RIWAYAT");
        mainContent.add(buatHalamanStok(), "STOK");
        mainContent.add(buatHalamanLaporan(), "LAPORAN");

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setPreferredSize(new Dimension(1146, 64));
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, PaletWarna.COKELAT_KAYU),
                BorderFactory.createMatteBorder(0, 0, 1, 0, PaletWarna.EMAS)));

        judulHalaman = buatLabel(
                ROLE_PEMILIK.equals(role) ? "Dashboard Pemilik" : "Transaksi Kasir",
                18, true, PaletWarna.TEKS_UTAMA);
        judulHalaman.setBorder(BorderFactory.createEmptyBorder(0, 28, 0, 0));
        JLabel profil = buatLabel(role + "  |  Tujuh Beradik",
                12, true, PaletWarna.KAYU_GELAP);
        profil.setOpaque(true);
        profil.setBackground(PaletWarna.PUTIH);
        profil.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PaletWarna.BORDER),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)));
        JPanel profilWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 22, 10));
        profilWrap.setOpaque(false);
        profilWrap.add(profil);
        topBar.add(judulHalaman, BorderLayout.WEST);
        topBar.add(profilWrap, BorderLayout.EAST);

        JPanel areaUtama = new PanelLatarSakura(muatGambar("gambar dashboard.jpeg"), 105);
        areaUtama.setLayout(new BorderLayout());
        areaUtama.add(topBar, BorderLayout.NORTH);
        areaUtama.add(mainContent, BorderLayout.CENTER);

        add(sidebar, BorderLayout.WEST);
        add(areaUtama, BorderLayout.CENTER);
        mainCards.show(mainContent, ROLE_PEMILIK.equals(role) ? "DASHBOARD" : "TRANSAKSI");
        revalidate();
        repaint();
    }

    private void bukaLoginKembali() {
        getContentPane().removeAll();
        setLayout(new BorderLayout());
        add(buatHalamanLogin(), BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private JButton tombolSidebar(String text) {
        JButton button = new TombolLempengKayu(text, muatGambarLempengKayu());
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));
        button.setPreferredSize(new Dimension(192, 74));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setForeground(PaletWarna.KAYU_GELAP);
        button.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 15));
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setRolloverEnabled(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private BufferedImage muatGambarLempengKayu() {
        if (gambarLempengKayu == null) {
            gambarLempengKayu = muatGambar("gambar kayu.jpeg");
        }
        return gambarLempengKayu;
    }

    private void tambahMenuSidebar(String text, String card) {
        JButton button = tombolSidebar(text);
        button.addActionListener(event -> pilihMenuSidebar(button, card));
        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(4));
        if (activeNavButton == null) {
            pilihMenuSidebar(button, card);
        }
    }

    private void pilihMenuSidebar(JButton button, String card) {
        if (activeNavButton != null && activeNavButton != button) {
            activeNavButton.setForeground(PaletWarna.PUTIH);
            activeNavButton.putClientProperty("active", Boolean.FALSE);
            activeNavButton.repaint();
        }
        activeNavButton = button;
        button.setForeground(PaletWarna.KAYU_GELAP);
        button.putClientProperty("active", Boolean.TRUE);
        button.repaint();
        if (judulHalaman != null) {
            judulHalaman.setText(judulUntukKartu(card));
        }
        mainCards.show(mainContent, card);
    }

    private String judulUntukKartu(String card) {
        if ("DASHBOARD".equals(card)) {
            return "Dashboard Pemilik";
        } else if ("TRANSAKSI".equals(card)) {
            return "Transaksi Kasir";
        } else if ("MENU".equals(card)) {
            return "Daftar Menu";
        } else if ("RIWAYAT".equals(card)) {
            return "Riwayat Transaksi";
        } else if ("STOK".equals(card)) {
            return "Stok Prasmanan";
        } else if ("LAPORAN".equals(card)) {
            return "Laporan Penjualan";
        }
        return "Warung Tujuh Beradik";
    }

    private JPanel buatHalamanDashboard(String role) {
        JPanel page = new JPanel();
        page.setOpaque(false);
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        JLabel heading = buatLabel("Ringkasan Hari Ini", 22, true, PaletWarna.TEKS_UTAMA);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 18, 0));
        page.add(heading);

        JPanel cards = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        cards.setOpaque(false);
        cards.add(kartuRingkasan("Pendapatan Hari Ini", "Rp 2.450.000", PaletWarna.MERAH_CABAI));
        cards.add(kartuRingkasan("Jumlah Transaksi", "86", PaletWarna.COKELAT_KAYU));
        cards.add(kartuRingkasan("Lauk Terjual", "412 porsi", PaletWarna.HIJAU_DAUN));
        cards.add(kartuRingkasan("Lauk Terlaris", "Rendang", PaletWarna.ORANYE_REMPAH));
        page.add(cards);
        page.add(Box.createVerticalStrut(18));
        page.add(panelJudulTabel("Penjualan Terbaru",
                new String[]{"Waktu", "Jenis Pelayanan", "Total", "Status"},
                new Object[][]{
                        {"12:42", "Prasmanan", "Rp 85.000", "Selesai"},
                        {"12:35", "Pemesanan melalui kasir", "Rp 42.000", "Selesai"},
                        {"12:20", "Prasmanan", "Rp 64.000", "Selesai"}
                }));
        return page;
    }

    private BufferedImage muatGambar(String namaFile) {
        File file = new File(namaFile);
        try {
            BufferedImage image = ImageIO.read(file);
            if (image == null) {
                throw new IOException("Format gambar tidak dikenali.");
            }
            return image;
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Tidak dapat memuat gambar latar: "
                            + file.getAbsolutePath(),
                    exception);
        }
    }

    private JPanel kartuRingkasan(String title, String value, java.awt.Color accent) {
        JPanel card = new JPanel();
        card.setPreferredSize(new Dimension(238, 118));
        card.setLayout(new BorderLayout());
        card.setBackground(PaletWarna.PUTIH);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, accent),
                BorderFactory.createLineBorder(PaletWarna.BORDER)));
        JLabel titleLabel = buatLabel(title, 12, false, PaletWarna.TEKS_SEKUNDER);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(16, 18, 0, 12));
        JLabel valueLabel = buatLabel(value, 21, true, PaletWarna.TEKS_UTAMA);
        valueLabel.setBorder(BorderFactory.createEmptyBorder(4, 18, 14, 12));
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel buatHalamanTransaksi() {
        JPanel page = new JPanel();
        page.setOpaque(false);
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        JLabel heading = buatLabel("Buat Transaksi", 22, true, PaletWarna.TEKS_UTAMA);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 18, 0));
        page.add(heading);
        JPanel duaKolom = new JPanel(new BorderLayout(20, 0));
        duaKolom.setOpaque(false);

        JPanel kiri = panelPutih();
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        kiri.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PaletWarna.BORDER),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        JLabel jenis = buatLabel("Jenis Pelayanan", 15, true, PaletWarna.TEKS_UTAMA);
        jenis.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel layanan = buatLabel("Prasmanan  |  Pemesanan melalui kasir",
                13, false, PaletWarna.HIJAU_DAUN);
        layanan.setAlignmentX(Component.LEFT_ALIGNMENT);
        kiri.add(jenis);
        kiri.add(Box.createVerticalStrut(8));
        kiri.add(layanan);
        kiri.add(Box.createVerticalStrut(18));
        kiri.add(panelJudulTabel("Daftar Menu",
                new String[]{"Nama Lauk", "Harga", "Jumlah"},
                new Object[][]{
                        {"Ayam Gulai", "Rp 18.000", "0"},
                        {"Rendang", "Rp 25.000", "0"},
                        {"Gulai Nangka", "Rp 12.000", "0"},
                        {"Ikan Balado", "Rp 20.000", "0"}
                }));

        JPanel kanan = panelPutih();
        kanan.setPreferredSize(new Dimension(320, 520));
        kanan.setLayout(new BoxLayout(kanan, BoxLayout.Y_AXIS));
        kanan.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PaletWarna.BORDER),
                BorderFactory.createEmptyBorder(24, 24, 24, 24)));
        JLabel ringkasan = buatLabel("Ringkasan Pembayaran", 15, true, PaletWarna.TEKS_UTAMA);
        ringkasan.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel totalLabel = buatLabel("Total", 12, false, PaletWarna.TEKS_SEKUNDER);
        totalLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel total = buatLabel("Rp 0", 30, true, PaletWarna.MERAH_CABAI);
        total.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel metode = buatLabel("Metode Pembayaran", 12, true, PaletWarna.TEKS_UTAMA);
        metode.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel pilihan = buatLabel("Tunai  |  QRIS", 13, false, PaletWarna.TEKS_SEKUNDER);
        pilihan.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel labelBayar = buatLabel("Jumlah Bayar", 12, true, PaletWarna.TEKS_UTAMA);
        labelBayar.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextField bayar = inputText();
        JButton simpan = new JButton("Simpan Transaksi");
        simpan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        simpan.setFont(new Font("Arial", Font.BOLD, 14));
        simpan.setForeground(PaletWarna.PUTIH);
        simpan.setBackground(PaletWarna.MERAH_CABAI);
        simpan.setBorderPainted(false);
        simpan.setFocusPainted(false);
        simpan.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        simpan.addActionListener(event ->
                JOptionPane.showMessageDialog(this,
                        "Tambahkan minimal satu item sebelum menyimpan transaksi.",
                        "Transaksi Belum Lengkap", JOptionPane.WARNING_MESSAGE));

        kanan.add(ringkasan);
        kanan.add(Box.createVerticalStrut(22));
        kanan.add(totalLabel);
        kanan.add(Box.createVerticalStrut(4));
        kanan.add(total);
        kanan.add(Box.createVerticalStrut(24));
        kanan.add(metode);
        kanan.add(Box.createVerticalStrut(8));
        kanan.add(pilihan);
        kanan.add(Box.createVerticalStrut(18));
        kanan.add(labelBayar);
        kanan.add(Box.createVerticalStrut(7));
        kanan.add(bayar);
        kanan.add(Box.createVerticalGlue());
        kanan.add(simpan);

        duaKolom.add(kiri, BorderLayout.CENTER);
        duaKolom.add(kanan, BorderLayout.EAST);
        page.add(duaKolom);
        return page;
    }

    private JPanel buatHalamanMenu(String role) {
        JPanel page = panelKonten("Daftar Menu Lauk", "gambar sakura.jpeg");
        if (ROLE_PEMILIK.equals(role)) {
            JButton tambah = new JButton("+ Tambah Menu");
            tambah.setBackground(PaletWarna.MERAH_CABAI);
            tambah.setForeground(PaletWarna.PUTIH);
            tambah.setFont(new Font("Arial", Font.BOLD, 13));
            tambah.setBorderPainted(false);
            tambah.setPreferredSize(new Dimension(150, 40));
            JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            aksi.setOpaque(false);
            aksi.setPreferredSize(new Dimension(1040, 48));
            aksi.add(tambah);
            page.add(aksi);
        }
        page.add(panelJudulTabel("Menu & Harga",
                new String[]{"ID", "Nama", "Jenis", "Harga", "Status"},
                new Object[][]{
                        {"M001", "Ayam Gulai", "Lauk", "Rp 18.000", "Tersedia"},
                        {"M002", "Rendang", "Lauk", "Rp 25.000", "Tersedia"},
                        {"M003", "Gulai Nangka", "Sayur", "Rp 12.000", "Tersedia"},
                        {"M004", "Ikan Balado", "Lauk", "Rp 20.000", "Tidak Tersedia"}
                }));
        return page;
    }

    private JPanel buatHalamanRiwayat() {
        JPanel page = panelKonten("Riwayat Transaksi", "gambar sakura.jpeg");
        page.add(panelJudulTabel("Transaksi",
                new String[]{"Tanggal", "Waktu", "Jenis Pelayanan", "Total", "Status", "Detail"},
                new Object[][]{
                        {"28/11/2026", "12:42", "Prasmanan", "Rp 85.000", "Selesai", "Lihat"},
                        {"28/11/2026", "12:35", "Pemesanan melalui kasir", "Rp 42.000", "Selesai", "Lihat"},
                        {"28/11/2026", "12:20", "Prasmanan", "Rp 64.000", "Selesai", "Lihat"}
                }));
        return page;
    }

    private JPanel buatHalamanStok() {
        JPanel page = panelKonten("Stok Prasmanan", "gambar sakura.jpeg");
        page.add(panelJudulTabel("Stok Hari Ini",
                new String[]{"Tanggal", "Menu", "Stok Awal", "Tambahan",
                        "Terjual", "Stok Fisik Akhir", "Selisih"},
                new Object[][]{
                        {"28/11/2026", "Ayam Gulai", "40", "20", "38", "22", "0"},
                        {"28/11/2026", "Rendang", "30", "15", "30", "15", "0"},
                        {"28/11/2026", "Ikan Balado", "25", "10", "27", "8", "-1"}
                }));
        return page;
    }

    private JPanel buatHalamanLaporan() {
        JPanel page = panelKonten("Laporan Penjualan", "gambar sakura.jpeg");
        JPanel cards = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        cards.setOpaque(false);
        cards.add(kartuRingkasan("Total Pendapatan", "Rp 2.450.000", PaletWarna.MERAH_CABAI));
        cards.add(kartuRingkasan("Jumlah Transaksi", "86", PaletWarna.COKELAT_KAYU));
        cards.add(kartuRingkasan("Jumlah Lauk Terjual", "412 porsi", PaletWarna.HIJAU_DAUN));
        cards.add(kartuRingkasan("Lauk Terlaris", "Rendang", PaletWarna.ORANYE_REMPAH));
        page.add(cards);
        page.add(Box.createVerticalStrut(18));
        page.add(panelJudulTabel("Ringkasan Periode",
                new String[]{"Menu", "Jumlah Terjual", "Pendapatan"},
                new Object[][]{
                        {"Rendang", "96 porsi", "Rp 2.400.000"},
                        {"Ayam Gulai", "82 porsi", "Rp 1.476.000"},
                        {"Ikan Balado", "74 porsi", "Rp 1.480.000"}
                }));
        return page;
    }

    private JPanel panelKonten(String title) {
        JPanel page = new JPanel();
        page.setOpaque(false);
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        JLabel heading = buatLabel(title, 22, true, PaletWarna.TEKS_UTAMA);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 18, 0));
        page.add(heading);
        return page;
    }

    private JPanel panelKonten(String title, String namaGambar) {
        JPanel page = new PanelLatarSakura(muatGambar(namaGambar), 125);
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        JLabel heading = buatLabel(title, 22, true, PaletWarna.TEKS_UTAMA);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 18, 0));
        page.add(heading);
        return page;
    }

    private JPanel panelPutih() {
        JPanel panel = new JPanel();
        panel.setBackground(PaletWarna.PUTIH);
        return panel;
    }

    private JPanel panelJudulTabel(String title, String[] columns, Object[][] data) {
        JPanel panel = panelPutih();
        panel.setLayout(new BorderLayout());
        panel.setBorder(BorderFactory.createLineBorder(PaletWarna.BORDER));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 360));

        JLabel heading = buatLabel(title, 15, true, PaletWarna.TEKS_UTAMA);
        heading.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        panel.add(heading, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(data, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.setRowHeight(40);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setForeground(PaletWarna.TEKS_UTAMA);
        table.setGridColor(PaletWarna.BORDER);
        table.setShowVerticalLines(false);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        table.getTableHeader().setForeground(PaletWarna.PUTIH);
        table.getTableHeader().setBackground(PaletWarna.COKELAT_KAYU);
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(center);
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, PaletWarna.BORDER));
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private static class TombolLempengKayu extends JButton {
        private final BufferedImage image;

        private TombolLempengKayu(String text, BufferedImage image) {
            super(text);
            this.image = image;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            int width = getWidth();
            int height = getHeight();
            boolean aktif = Boolean.TRUE.equals(getClientProperty("active"));
            boolean logout = Boolean.TRUE.equals(getClientProperty("logout"));
            boolean hover = getModel().isRollover() && !aktif && !logout;

            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new java.awt.Color(30, 18, 12, 105));
            g2.fillRoundRect(4, 6, width - 9, height - 10, 14, 14);

            int imageX = 0;
            int imageY = 0;
            int imageWidth = width - 5;
            int imageHeight = height - 8;
            int sourceTop = (int) (image.getHeight() * 0.22);
            int sourceBottom = (int) (image.getHeight() * 0.62);
            g2.drawImage(image,
                    imageX, imageY, imageWidth, imageHeight,
                    0, sourceTop, image.getWidth(), sourceBottom, this);

            if (logout) {
                g2.setColor(new java.awt.Color(120, 35, 25, 125));
                g2.fillRoundRect(2, 2, width - 7, height - 10, 12, 12);
            } else if (aktif) {
                g2.setColor(new java.awt.Color(233, 185, 73, 92));
                g2.fillRoundRect(2, 2, width - 7, height - 10, 12, 12);
            } else if (hover) {
                g2.setColor(new java.awt.Color(255, 242, 211, 82));
                g2.fillRoundRect(2, 2, width - 7, height - 10, 12, 12);
            }

            g2.setColor(aktif
                    ? PaletWarna.MERAH_CABAI
                    : logout ? PaletWarna.ORANYE_REMPAH : PaletWarna.KAYU_TERANG);
            g2.setStroke(new java.awt.BasicStroke(aktif ? 2.5f : 1.5f));
            g2.drawRoundRect(2, 2, width - 7, height - 10, 12, 12);

            super.paintComponent(g2);
            g2.dispose();
        }
    }

    private static class PanelKayu extends JPanel {
        private BufferedImage backgroundImage;

        private PanelKayu() {
            setOpaque(true);
        }

        private void setBackgroundImage(BufferedImage image) {
            backgroundImage = image;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g2 = (Graphics2D) graphics.create();
            int width = getWidth();
            int height = getHeight();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            if (backgroundImage != null) {
                double scale = Math.max(
                        (double) width / backgroundImage.getWidth(),
                        (double) height / backgroundImage.getHeight());
                int imageWidth = (int) Math.ceil(backgroundImage.getWidth() * scale);
                int imageHeight = (int) Math.ceil(backgroundImage.getHeight() * scale);
                int x = (width - imageWidth) / 2;
                int y = (height - imageHeight) / 2;
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.drawImage(backgroundImage, x, y, imageWidth, imageHeight, this);
                g2.setColor(new java.awt.Color(52, 31, 24, 55));
                g2.fillRect(0, 0, width, height);
                g2.dispose();
                return;
            }

            g2.setPaint(new GradientPaint(0, 0, PaletWarna.KAYU_TERANG,
                    width, height, PaletWarna.KAYU_GELAP));
            g2.fillRect(0, 0, width, height);

            for (int y = 12; y < height; y += 24) {
                Path2D grain = new Path2D.Float();
                grain.moveTo(0, y);
                for (int x = 0; x < width; x += 48) {
                    grain.curveTo(x + 12, y - 5, x + 34, y + 5, x + 48, y);
                }
                g2.setColor(new java.awt.Color(244, 208, 164, 24));
                g2.draw(grain);
                g2.setColor(new java.awt.Color(38, 19, 13, 22));
                g2.drawLine(0, y + 1, width, y + 1);
            }

            g2.dispose();
        }
    }

    private static class PanelLatarSakura extends JPanel {
        private final BufferedImage image;
        private final int overlayAlpha;

        private PanelLatarSakura(BufferedImage image, int overlayAlpha) {
            this.image = image;
            this.overlayAlpha = overlayAlpha;
            setOpaque(true);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g2 = (Graphics2D) graphics.create();
            int panelWidth = getWidth();
            int panelHeight = getHeight();
            double scale = Math.max(
                    (double) panelWidth / image.getWidth(),
                    (double) panelHeight / image.getHeight());
            int imageWidth = (int) Math.ceil(image.getWidth() * scale);
            int imageHeight = (int) Math.ceil(image.getHeight() * scale);
            int x = (panelWidth - imageWidth) / 2;
            int y = (panelHeight - imageHeight) / 2;

            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(image, x, y, imageWidth, imageHeight, this);
            g2.setColor(new java.awt.Color(255, 250, 239, overlayAlpha));
            g2.fillRect(0, 0, panelWidth, panelHeight);
            g2.dispose();
        }
    }

    private static class HiasanBunga extends JPanel {
        private HiasanBunga() {
            setOpaque(false);
            setPreferredSize(new Dimension(52, 62));
            setMinimumSize(new Dimension(52, 62));
            setMaximumSize(new Dimension(52, 62));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            Path2D stem = new Path2D.Float();
            stem.moveTo(25, 55);
            stem.curveTo(20, 45, 32, 39, 26, 30);
            g2.setColor(PaletWarna.HIJAU_DAUN);
            g2.draw(stem);
            g2.fillOval(17, 41, 10, 5);
            g2.fillOval(27, 35, 10, 5);

            gambarBunga(g2, 26, 23, 7, PaletWarna.BUNGA);
            gambarBunga(g2, 13, 42, 4, PaletWarna.EMAS);
            g2.dispose();
        }

        private void gambarBunga(Graphics2D g2, int centerX, int centerY,
                int petalSize, java.awt.Color petalColor) {
            g2.setColor(petalColor);
            for (int petal = 0; petal < 5; petal++) {
                double angle = petal * Math.PI * 2 / 5;
                int x = centerX + (int) (Math.cos(angle) * petalSize * 0.75)
                        - petalSize / 2;
                int y = centerY + (int) (Math.sin(angle) * petalSize * 0.75)
                        - petalSize / 2;
                g2.fillOval(x, y, petalSize, petalSize);
            }
            g2.setColor(PaletWarna.EMAS);
            g2.fillOval(centerX - petalSize / 3, centerY - petalSize / 3,
                    Math.max(3, petalSize * 2 / 3), Math.max(3, petalSize * 2 / 3));
        }
    }

    public static void main(String[] args) {
        warung.App.main(args);
    }
}
