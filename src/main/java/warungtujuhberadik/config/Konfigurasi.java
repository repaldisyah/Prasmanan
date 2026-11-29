package warungtujuhberadik.config;

import java.awt.Color;
import java.nio.file.Path;


public final class Konfigurasi {
    public static final String NAMA_APLIKASI = "Sistem Informasi Warung Tujuh Beradik";
    public static final Path FILE_DATA = Path.of("data", "warung.dat");
    public static final Path GAMBAR_DASHBOARD = Path.of("gambar dashboard.jpeg");
    public static final Path GAMBAR_KAYU = Path.of("gambar kayu.jpeg");
    public static final Path GAMBAR_SAKURA = Path.of("gambar sakura.jpeg");
    public static final Path GAMBAR_SIDEBAR = Path.of("gambar sidebar.jpeg");
    public static final Color PUTIH = Color.decode("#FFFFFF");
    public static final Color EMAS = Color.decode("#E9B949");
    public static final Color MERAH_CABAI = Color.decode("#A83226");
    public static final Color HIJAU_DAUN = Color.decode("#527A3B");
    public static final Color ORANYE_REMPAH = Color.decode("#D98236");
    public static final Color COKELAT_KAYU = Color.decode("#79513A");
    public static final Color LATAR = Color.decode("#F7F5F1");
    public static final Color TEKS_UTAMA = Color.decode("#2F2925");
    public static final Color TEKS_SEKUNDER = Color.decode("#756B64");
    public static final Color BORDER = Color.decode("#E5DED7");
    public static final Color SAKURA_FALLBACK = Color.decode("#F5CED7");
    public static final Color SAKURA_LAPISAN = new Color(255, 255, 255, 55);
    public static final Color SAKURA_TEKS = COKELAT_KAYU;
    public static final Color SAKURA_BORDER = Color.decode("#E8B6C0");
    public static final Color SIDEBAR_FALLBACK = COKELAT_KAYU;
    public static final Color SIDEBAR_LAPISAN = new Color(255, 248, 238, 95);
    public static final Color SIDEBAR_TOMBOL = Color.decode("#FFF8EF");
    public static final Color SIDEBAR_TEKS = COKELAT_KAYU;
    public static final Color SIDEBAR_BORDER = BORDER;
    public static final int LEBAR_JENDELA = 1100;
    public static final int TINGGI_JENDELA = 700;
    public static final int LEBAR_MINIMUM = 960;
    public static final int TINGGI_MINIMUM = 600;

    private Konfigurasi() {}
}
