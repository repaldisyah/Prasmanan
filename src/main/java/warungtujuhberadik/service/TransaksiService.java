package warungtujuhberadik.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;
import warungtujuhberadik.model.DatabaseData;
import warungtujuhberadik.model.DetailTransaksi;
import warungtujuhberadik.model.Keranjang;
import warungtujuhberadik.model.Menu;
import warungtujuhberadik.model.MetodePembayaran;
import warungtujuhberadik.model.Pembayaran;
import warungtujuhberadik.model.Pengguna;
import warungtujuhberadik.model.Peran;
import warungtujuhberadik.model.StatusMenu;
import warungtujuhberadik.model.StatusPembayaran;
import warungtujuhberadik.model.StatusTransaksi;
import warungtujuhberadik.model.Transaksi;
import warungtujuhberadik.repository.DataRepository;
import warungtujuhberadik.util.GeneratorId;

public final class TransaksiService {
    private final DataRepository repository;
    public TransaksiService(DataRepository repository) { this.repository = Objects.requireNonNull(repository); }

    public Transaksi simpanTransaksi(Pengguna pelaku, Keranjang keranjang, MetodePembayaran metode, BigDecimal jumlahBayar) {
        if (pelaku == null) throw new AksesDitolakException("Pengguna wajib login.");
        if (keranjang == null || keranjang.isSudahDisimpan()) throw new IllegalStateException("Keranjang sudah disimpan atau tidak tersedia.");
        if (keranjang.isKosong()) throw new IllegalArgumentException("Keranjang tidak boleh kosong.");
        if (metode == null || jumlahBayar == null) throw new IllegalArgumentException("Pembayaran belum lengkap.");
        validasiUang(jumlahBayar);
        DatabaseData data = data();
        BigDecimal total = keranjang.hitungTotal();
        if (metode == MetodePembayaran.TUNAI && jumlahBayar.compareTo(total) < 0) throw new IllegalArgumentException("Jumlah bayar kurang dari total.");
        if (metode == MetodePembayaran.QRIS_EWALLET && jumlahBayar.compareTo(total) != 0) throw new IllegalArgumentException("Pembayaran QRIS harus sama dengan total.");
        List<Menu> menuSaatIni = keranjang.getItem().stream().map(item -> data.getMenu().stream()
                .filter(menu -> menu.getIdMenu().equals(item.getIdMenu())).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Menu tidak ditemukan: " + item.getNamaMenu())))
                .toList();
        if (menuSaatIni.stream().anyMatch(menu -> menu.getStatus() != StatusMenu.TERSEDIA)) {
            throw new IllegalArgumentException("Ada menu yang tidak tersedia saat disimpan.");
        }
        LocalDate tanggal = LocalDate.now();
        String id = GeneratorId.idTransaksiBerikutnya(data.getTransaksi(), tanggal);
        List<DetailTransaksi> detail = java.util.stream.IntStream.range(0, keranjang.getItem().size())
                .mapToObj(i -> detail(id, i + 1, menuSaatIni.get(i), keranjang.getItem().get(i).getJumlah())).toList();
        Transaksi transaksi = new Transaksi(id, pelaku.getIdUser(), tanggal, LocalTime.now(), detail, StatusTransaksi.SELESAI);
        Pembayaran pembayaran = new Pembayaran(GeneratorId.idPembayaran(id), id, metode, jumlahBayar.setScale(0), LocalDateTime.now(), StatusPembayaran.LUNAS);
        data.getTransaksi().add(transaksi);
        data.getPembayaran().add(pembayaran);
        try {
            repository.simpanData(data);
            keranjang.tandaiSudahDisimpan();
            return transaksi;
        } catch (Exception e) {
            data.getTransaksi().remove(transaksi);
            data.getPembayaran().remove(pembayaran);
            throw new IllegalStateException("Transaksi tidak dapat disimpan.", e);
        }
    }

    public Pembayaran cariPembayaran(String idTransaksi) {
        return data().getPembayaran().stream().filter(p -> p.getIdTransaksi().equals(idTransaksi)).findFirst().orElse(null);
    }

    public List<Transaksi> riwayat(Pengguna pelaku) {
        if (pelaku == null) throw new AksesDitolakException("Pengguna wajib login.");
        return pelaku.getPeran() == Peran.ADMIN ? List.copyOf(data().getTransaksi()) : data().getTransaksi().stream().filter(t -> t.getIdUser().equals(pelaku.getIdUser())).toList();
    }

    public List<Transaksi> cariRiwayat(Pengguna pelaku, String bagianNomor, LocalDate tanggalAtauNull) {
        String bagian = bagianNomor == null ? "" : bagianNomor.trim().toLowerCase();
        return riwayat(pelaku).stream().filter(t -> t.getIdTransaksi().toLowerCase().contains(bagian) && (tanggalAtauNull == null || t.getTanggal().equals(tanggalAtauNull))).toList();
    }

    private DetailTransaksi detail(String id, int urutan, Menu menu, int jumlah) {
        return new DetailTransaksi(GeneratorId.idDetail(id, urutan), id, menu.getIdMenu(), menu.getNamaMenu(), jumlah, menu.getHarga());
    }

    private void validasiUang(BigDecimal jumlahBayar) {
        if (jumlahBayar.scale() > 0 || jumlahBayar.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Jumlah bayar harus bilangan rupiah tidak negatif.");
        }
    }
    private DatabaseData data() { try { return repository.muatData(); } catch (Exception e) { throw new IllegalStateException("Data tidak dapat dimuat.", e); } }
}
