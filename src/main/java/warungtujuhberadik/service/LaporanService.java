package warungtujuhberadik.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import warungtujuhberadik.model.BarisLaporanMenu;
import warungtujuhberadik.model.DatabaseData;
import warungtujuhberadik.model.DetailTransaksi;
import warungtujuhberadik.model.Pengguna;
import warungtujuhberadik.model.Peran;
import warungtujuhberadik.model.RingkasanLaporan;
import warungtujuhberadik.model.StatusTransaksi;
import warungtujuhberadik.model.Transaksi;
import warungtujuhberadik.repository.DataRepository;

public final class LaporanService {
    private final DataRepository repository;
    public LaporanService(DataRepository repository) { this.repository = Objects.requireNonNull(repository); }

    public RingkasanLaporan laporanHarian(Pengguna pelaku, LocalDate tanggal) {
        admin(pelaku);
        if (tanggal == null) throw new IllegalArgumentException("Tanggal wajib diisi.");
        return buat("Harian " + tanggal, data().getTransaksi().stream().filter(t -> t.getTanggal().equals(tanggal)).toList());
    }

    public RingkasanLaporan laporanBulanan(Pengguna pelaku, YearMonth bulan) {
        admin(pelaku);
        if (bulan == null) throw new IllegalArgumentException("Bulan wajib diisi.");
        return buat("Bulan " + bulan, data().getTransaksi().stream().filter(t -> YearMonth.from(t.getTanggal()).equals(bulan)).toList());
    }

    private RingkasanLaporan buat(String judul, List<Transaksi> kandidat) {
        List<Transaksi> transaksi = kandidat.stream().filter(t -> t.getStatus() == StatusTransaksi.SELESAI).toList();
        BigDecimal pendapatan = transaksi.stream().map(Transaksi::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        Map<String, BarisBuilder> agregat = new LinkedHashMap<>();
        for (Transaksi t : transaksi) for (DetailTransaksi d : t.getDetail()) {
            agregat.computeIfAbsent(d.getNamaMenu(), BarisBuilder::new).tambah(d);
        }
        List<BarisLaporanMenu> baris = agregat.values().stream().map(BarisBuilder::buat)
                .sorted(Comparator.comparingInt(BarisLaporanMenu::jumlahTerjual).reversed()).toList();
        int porsi = baris.stream().mapToInt(BarisLaporanMenu::jumlahTerjual).sum();
        int tertinggi = baris.stream().mapToInt(BarisLaporanMenu::jumlahTerjual).max().orElse(0);
        List<BarisLaporanMenu> terlaris = baris.stream().filter(b -> b.jumlahTerjual() == tertinggi && tertinggi > 0).toList();
        return new RingkasanLaporan(judul, pendapatan, transaksi.size(), porsi, baris, terlaris, transaksi);
    }

    private void admin(Pengguna pelaku) { if (pelaku == null || pelaku.getPeran() != Peran.ADMIN) throw new AksesDitolakException("Hanya admin yang boleh melihat laporan."); }
    private DatabaseData data() { try { return repository.muatData(); } catch (Exception e) { throw new IllegalStateException("Data tidak dapat dimuat.", e); } }

    private static final class BarisBuilder {
        private final String namaMenu;
        private int jumlah;
        private BigDecimal nilai = BigDecimal.ZERO;
        BarisBuilder(String namaMenu) { this.namaMenu = namaMenu; }
        void tambah(DetailTransaksi detail) { jumlah += detail.getJumlah(); nilai = nilai.add(detail.getSubtotal()); }
        BarisLaporanMenu buat() { return new BarisLaporanMenu(namaMenu, jumlah, nilai); }
    }
}
