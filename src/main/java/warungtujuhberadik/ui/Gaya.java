package warungtujuhberadik.ui;

import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.JTableHeader;
import warungtujuhberadik.config.Konfigurasi;

final class Gaya {
    private Gaya() {}
    static JLabel judul(String teks) { JLabel l = new JLabel(teks); l.setFont(new Font("SansSerif", Font.BOLD, 22)); return l; }
    static JButton tombol(String teks, Color latar, Color teksWarna) {
        JButton b = new JButton(teks); b.setBackground(latar); b.setForeground(teksWarna); b.setFocusPainted(false); b.setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14)); return b;
    }
    static JButton utama(String teks) { return tombol(teks, Konfigurasi.SLATE_BLUE, Color.WHITE); }
    static JButton sekunder(String teks) { return tombol(teks, Color.WHITE, Konfigurasi.SLATE_BLUE); }
    static JButton hapus(String teks) { return tombol(teks, Konfigurasi.MERAH, Color.WHITE); }
    static void tabel(JTable t) {
        t.setRowHeight(36); t.setFillsViewportHeight(true); t.setShowVerticalLines(false); t.setGridColor(new Color(220,225,230));
        t.setSelectionBackground(new Color(255,236,170)); t.setSelectionForeground(Color.BLACK); t.setAutoCreateRowSorter(true);
        JTableHeader h = t.getTableHeader(); h.setBackground(Konfigurasi.DEEP_NAVY); h.setForeground(Color.WHITE); h.setFont(h.getFont().deriveFont(Font.BOLD)); h.setReorderingAllowed(false);
    }
}
