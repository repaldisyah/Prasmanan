package warungtujuhberadik;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import warungtujuhberadik.model.DatabaseData;
import warungtujuhberadik.model.Kasir;
import warungtujuhberadik.model.Keranjang;
import warungtujuhberadik.model.Menu;
import warungtujuhberadik.model.MetodePembayaran;
import warungtujuhberadik.model.Pengguna;
import warungtujuhberadik.repository.FileDataRepository;
import warungtujuhberadik.service.AuthService;
import warungtujuhberadik.service.TransaksiService;
public final class Stage2SelfCheck {
    private Stage2SelfCheck() {}

    public static void main(String[] args) throws Exception {
        Path folder = Files.createTempDirectory("warung-stage2-");
        try {
            Path file = folder.resolve("nested").resolve("warung.dat");
            FileDataRepository repository = new FileDataRepository(file);
            AuthService auth = new AuthService(repository);
            char[] password = "kasir123".toCharArray();
            Pengguna kasir = auth.login("kasir", password);
            assert password[0] == '\0' : "Password harus dibersihkan";
            assert kasir instanceof Kasir;

            DatabaseData data = repository.muatData();
            assert Files.exists(file) : "Seed harus tersimpan otomatis";
            assert !Files.exists(file.resolveSibling("warung.dat.tmp")) : "File sementara harus dibersihkan";
            Menu ayam = data.getMenu().get(0);
            Keranjang keranjang = new Keranjang();
            keranjang.tambahItem(ayam, 2);
            assert keranjang.hitungTotal().compareTo(BigDecimal.valueOf(20_000)) == 0;
            TransaksiService transaksiService = new TransaksiService(repository);
            var transaksi = transaksiService.simpanTransaksi(kasir, keranjang, MetodePembayaran.TUNAI, BigDecimal.valueOf(25_000));
            assert transaksi.getDetail().get(0).getNamaMenu().equals("Ayam");
            assert keranjang.isSudahDisimpan();
            boolean ditolak = false;
            try { transaksiService.simpanTransaksi(kasir, keranjang, MetodePembayaran.TUNAI, BigDecimal.valueOf(25_000)); }
            catch (IllegalStateException expected) { ditolak = true; }
            assert ditolak : "Simpan ganda harus ditolak";
            assert new FileDataRepository(file).muatData().getTransaksi().size() == 1;
            cekFileKorup(folder);
            System.out.println("Stage 2 self-check lulus.");
        } finally {
            Files.walk(folder).sorted(Comparator.reverseOrder()).forEach(path -> path.toFile().delete());
        }
    }

    private static void cekFileKorup(Path folder) throws Exception {
        Path file = folder.resolve("corrupt.dat");
        byte[] isiLama = "data-lama".getBytes();
        Files.write(file, isiLama);
        boolean ditolak = false;
        try { new FileDataRepository(file).muatData(); }
        catch (Exception expected) { ditolak = true; }
        assert ditolak : "File korup harus ditolak";
        assert java.util.Arrays.equals(isiLama, Files.readAllBytes(file)) : "File korup tidak boleh ditimpa";
    }
}
