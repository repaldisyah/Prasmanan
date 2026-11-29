package warungtujuhberadik.ui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import javax.swing.JPanel;

/** Panel dekoratif dengan fallback warna saat aset gambar tidak tersedia. */
class LatarGambarPanel extends JPanel {
    private final BufferedImage gambar;
    private final Color fallback;
    private final Color lapisan;
    private final boolean bagianAtas;

    LatarGambarPanel(Path lokasi, Color fallback, Color lapisan) {
        this(lokasi, fallback, lapisan, false);
    }

    LatarGambarPanel(Path lokasi, Color fallback, Color lapisan, boolean bagianAtas) {
        this.fallback = fallback;
        this.lapisan = lapisan;
        this.bagianAtas = bagianAtas;
        this.gambar = baca(lokasi);
        setOpaque(true);
        setBackground(fallback);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            if (gambar == null) {
                g.setColor(fallback);
                g.fillRect(0, 0, getWidth(), getHeight());
                return;
            }
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            if (bagianAtas) {
                int tinggiSumber = Math.max(1, gambar.getHeight() * 28 / 100);
                double skala = Math.max((double) getWidth() / gambar.getWidth(),
                        (double) getHeight() / tinggiSumber);
                int lebar = (int) Math.ceil(gambar.getWidth() * skala);
                int tinggi = (int) Math.ceil(tinggiSumber * skala);
                int kiri = (getWidth() - lebar) / 2;
                g.drawImage(gambar, kiri, 0, kiri + lebar, tinggi,
                        0, 0, gambar.getWidth(), tinggiSumber, null);
            } else {
                double skala = Math.max((double) getWidth() / gambar.getWidth(), (double) getHeight() / gambar.getHeight());
                int lebar = (int) Math.ceil(gambar.getWidth() * skala);
                int tinggi = (int) Math.ceil(gambar.getHeight() * skala);
                g.drawImage(gambar, (getWidth() - lebar) / 2, (getHeight() - tinggi) / 2, lebar, tinggi, null);
            }
            g.setColor(lapisan);
            g.fillRect(0, 0, getWidth(), getHeight());
        } finally {
            g.dispose();
        }
    }

    private static BufferedImage baca(Path lokasi) {
        try {
            return Files.isRegularFile(lokasi) ? ImageIO.read(lokasi.toFile()) : null;
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }
}
