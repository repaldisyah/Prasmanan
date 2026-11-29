package warungtujuhberadik.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.JTableHeader;
import warungtujuhberadik.config.Konfigurasi;

final class Gaya {
    private Gaya() {}
    static JLabel judul(String teks) { JLabel l = new JLabel(teks); l.setFont(new Font("SansSerif", Font.BOLD, 22)); return l; }
    static JButton tombol(String teks, Color latar, Color teksWarna) {
        JButton b = new JButton(teks); b.setBackground(latar); b.setForeground(teksWarna); b.setFocusPainted(false); b.setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14)); return b;
    }
    static JButton utama(String teks) { return tombol(teks, Konfigurasi.MERAH_CABAI, Konfigurasi.PUTIH); }
    static JButton sekunder(String teks) {
        JButton b = tombol(teks, Konfigurasi.PUTIH, Konfigurasi.MERAH_CABAI);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Konfigurasi.MERAH_CABAI),
                BorderFactory.createEmptyBorder(8, 13, 8, 13)));
        return b;
    }
    static JButton aksen(String teks) { return tombol(teks, Konfigurasi.EMAS, Konfigurasi.TEKS_UTAMA); }
    static JButton hapus(String teks) {
        JButton b = tombol(teks, Color.decode("#F8E8E5"), Konfigurasi.MERAH_CABAI);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Konfigurasi.MERAH_CABAI),
                BorderFactory.createEmptyBorder(8, 13, 8, 13)));
        return b;
    }
    static void input(JComponent komponen) {
        komponen.setBackground(Konfigurasi.PUTIH);
        komponen.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Konfigurasi.BORDER),
                BorderFactory.createEmptyBorder(4, 7, 4, 7)));
        if (komponen instanceof JSpinner) {
            JSpinner spinner = (JSpinner) komponen;
            if (spinner.getEditor() instanceof JSpinner.DefaultEditor) {
                JSpinner.DefaultEditor editor = (JSpinner.DefaultEditor) spinner.getEditor();
                JTextField bidang = editor.getTextField();
                bidang.setBackground(Konfigurasi.PUTIH);
                bidang.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
            }
        }
    }
    static JScrollPane gulir(JTable tabel) {
        JScrollPane gulir = new JScrollPane(tabel);
        gulir.setBorder(BorderFactory.createLineBorder(Konfigurasi.BORDER));
        gulir.getViewport().setBackground(Konfigurasi.PUTIH);
        return gulir;
    }
    static void tabel(JTable t) {
        t.setRowHeight(36); t.setFillsViewportHeight(true); t.setShowVerticalLines(false); t.setGridColor(Konfigurasi.BORDER);
        t.setBackground(Konfigurasi.PUTIH); t.setForeground(Konfigurasi.TEKS_UTAMA);
        t.setSelectionBackground(Color.decode("#F8EFCF")); t.setSelectionForeground(Konfigurasi.TEKS_UTAMA); t.setAutoCreateRowSorter(true);
        JTableHeader h = t.getTableHeader(); h.setBackground(Konfigurasi.SAKURA_FALLBACK); h.setForeground(Konfigurasi.COKELAT_KAYU); h.setFont(h.getFont().deriveFont(Font.BOLD)); h.setDefaultRenderer(new HeaderTabelRenderer()); h.setReorderingAllowed(false);
    }

    private static final class HeaderTabelRenderer extends LatarGambarPanel implements TableCellRenderer {
        private final JLabel teks = new JLabel("", JLabel.CENTER);

        private HeaderTabelRenderer() {
            super(Konfigurasi.GAMBAR_DASHBOARD, Konfigurasi.SAKURA_FALLBACK,
                    Konfigurasi.SAKURA_LAPISAN, true);
            setLayout(new BorderLayout());
            setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, Konfigurasi.BORDER));
            teks.setForeground(Konfigurasi.COKELAT_KAYU);
            teks.setFont(teks.getFont().deriveFont(Font.BOLD));
            teks.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
            teks.setOpaque(false);
            add(teks, BorderLayout.CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            teks.setText(value == null ? "" : value.toString());
            return this;
        }
    }

}
