package warungtujuhberadik.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import warungtujuhberadik.model.DatabaseData;
import warungtujuhberadik.model.Menu;
import warungtujuhberadik.model.Pengguna;
import warungtujuhberadik.model.Peran;
import warungtujuhberadik.model.StatusMenu;
import warungtujuhberadik.repository.DataRepository;
import warungtujuhberadik.util.GeneratorId;

public final class MenuService {
    private final DataRepository repository;
    public MenuService(DataRepository repository) { this.repository = Objects.requireNonNull(repository); }

    public List<Menu> daftarMenu(Pengguna pelaku) {
        DatabaseData data = data();
        if (pelaku != null && pelaku.getPeran() == Peran.ADMIN) return List.copyOf(data.getMenu());
        return data.getMenu().stream().filter(m -> m.getStatus() == StatusMenu.TERSEDIA).toList();
    }

    public List<Menu> daftarMenuTersedia() {
        return data().getMenu().stream().filter(m -> m.getStatus() == StatusMenu.TERSEDIA).toList();
    }

    public List<Menu> cariMenu(Pengguna pelaku, String kataKunci) {
        String kata = kataKunci == null ? "" : kataKunci.trim().toLowerCase(Locale.ROOT);
        return daftarMenu(pelaku).stream().filter(m -> m.getNamaMenu().toLowerCase(Locale.ROOT).contains(kata)).toList();
    }

    public Menu tambahMenu(Pengguna pelaku, String nama, String jenis, BigDecimal harga, StatusMenu status) {
        admin(pelaku);
        String namaBersih = validasi(nama, jenis, harga, status);
        DatabaseData data = data();
        namaUnik(data, namaBersih, null);
        Menu menu = new Menu(GeneratorId.idMenuBerikutnya(data.getMenu()), namaBersih, harga.setScale(0), jenis.trim(), status);
        data.getMenu().add(menu);
        simpan(data);
        return menu;
    }

    public void ubahMenu(Pengguna pelaku, String idMenu, String nama, String jenis, BigDecimal harga, StatusMenu status) {
        admin(pelaku);
        String namaBersih = validasi(nama, jenis, harga, status);
        DatabaseData data = data();
        Menu menu = cari(data, idMenu);
        namaUnik(data, namaBersih, idMenu);
        menu.setNamaMenu(namaBersih); menu.setJenisMenu(jenis.trim()); menu.setHarga(harga.setScale(0)); menu.setStatus(status);
        simpan(data);
    }

    public void hapusMenu(Pengguna pelaku, String idMenu) {
        admin(pelaku);
        DatabaseData data = data();
        cari(data, idMenu);
        boolean dipakai = data.getTransaksi().stream().flatMap(t -> t.getDetail().stream())
                .anyMatch(d -> d.getIdMenu().equals(idMenu));
        if (dipakai) throw new IllegalArgumentException("Menu sudah dipakai transaksi; ubah status menjadi tidak tersedia.");
        data.getMenu().removeIf(m -> m.getIdMenu().equals(idMenu));
        simpan(data);
    }

    private String validasi(String nama, String jenis, BigDecimal harga, StatusMenu status) {
        if (nama == null || nama.trim().isEmpty()) throw new IllegalArgumentException("Nama menu wajib diisi.");
        if (jenis == null || jenis.trim().isEmpty()) throw new IllegalArgumentException("Jenis menu wajib diisi.");
        if (harga == null || harga.compareTo(BigDecimal.ZERO) <= 0 || harga.stripTrailingZeros().scale() > 0) {
            throw new IllegalArgumentException("Harga harus bilangan rupiah lebih dari nol.");
        }
        if (status == null) throw new IllegalArgumentException("Status menu wajib dipilih.");
        return nama.trim();
    }

    private void namaUnik(DatabaseData data, String nama, String idKecuali) {
        boolean ada = data.getMenu().stream().anyMatch(m -> !m.getIdMenu().equals(idKecuali)
                && m.getNamaMenu().trim().equalsIgnoreCase(nama));
        if (ada) throw new IllegalArgumentException("Nama menu sudah digunakan.");
    }

    private Menu cari(DatabaseData data, String id) {
        return data.getMenu().stream().filter(m -> m.getIdMenu().equals(id)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Menu tidak ditemukan."));
    }

    private void admin(Pengguna pelaku) {
        if (pelaku == null || pelaku.getPeran() != Peran.ADMIN) throw new AksesDitolakException("Hanya admin yang boleh mengelola menu.");
    }

    private DatabaseData data() {
        try { return repository.muatData(); }
        catch (Exception e) { throw new IllegalStateException("Data tidak dapat dimuat.", e); }
    }
    private void simpan(DatabaseData data) { try { repository.simpanData(data); } catch (Exception e) { throw new IllegalStateException("Data tidak dapat disimpan.", e); } }
}
