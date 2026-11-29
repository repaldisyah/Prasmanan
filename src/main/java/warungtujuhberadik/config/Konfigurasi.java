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
    public static final Color DEEP_NAVY = Color.decode("#1B365D");
    public static final Color SLATE_BLUE = Color.decode("#2E6B9E");
    public static final Color HIJAU = Color.decode("#2E7D32");
    public static final Color AMBER = Color.decode("#ED6C02");
    public static final Color MERAH = Color.decode("#D32F2F");
    public static final Color LATAR = Color.decode("#F5F7FA");
    public static final int LEBAR_JENDELA = 1100;
    public static final int TINGGI_JENDELA = 700;
    public static final int LEBAR_MINIMUM = 960;
    public static final int TINGGI_MINIMUM = 600;

    private Konfigurasi() {}
}
