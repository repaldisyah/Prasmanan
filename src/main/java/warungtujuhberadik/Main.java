package warungtujuhberadik;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import warungtujuhberadik.config.Konfigurasi;
import warungtujuhberadik.repository.DataRepository;
import warungtujuhberadik.repository.FileDataRepository;
import warungtujuhberadik.service.AuthService;
import warungtujuhberadik.service.LaporanService;
import warungtujuhberadik.service.MenuService;
import warungtujuhberadik.service.StrukService;
import warungtujuhberadik.service.TransaksiService;
import warungtujuhberadik.ui.LoginFrame;

public final class Main {
    private Main() {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
                DataRepository repository = new FileDataRepository(Konfigurasi.FILE_DATA);
                repository.muatData();
                AuthService auth = new AuthService(repository);
                new LoginFrame(auth, new MenuService(repository), new TransaksiService(repository),
                        new LaporanService(repository), new StrukService()).setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                        "Data aplikasi tidak dapat dibaca: " + e.getMessage(),
                        Konfigurasi.NAMA_APLIKASI, JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
