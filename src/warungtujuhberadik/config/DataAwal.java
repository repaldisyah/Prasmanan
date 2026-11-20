package warungtujuhberadik.config;

import java.math.BigDecimal;
import java.util.Arrays;
import warungtujuhberadik.model.Admin;
import warungtujuhberadik.model.DatabaseData;
import warungtujuhberadik.model.Kasir;
import warungtujuhberadik.model.Menu;
import warungtujuhberadik.model.StatusMenu;
import warungtujuhberadik.util.PasswordUtil;

/** Membuat data demo pertama saat file penyimpanan belum ada. */
public final class DataAwal {
    private DataAwal() {}

    public static DatabaseData buat() {
        DatabaseData data = new DatabaseData();
        data.getPengguna().add(new Admin("U001", "admin", hash("admin123"), "Pemilik"));
        data.getPengguna().add(new Kasir("U002", "kasir", hash("kasir123"), "Kasir 1"));

        data.getMenu().add(menu("M001", "Ayam", 10_000, "Lauk"));
        data.getMenu().add(menu("M002", "Ikan", 8_000, "Lauk"));
        data.getMenu().add(menu("M003", "Nasi", 5_000, "Nasi"));
        data.getMenu().add(menu("M004", "Es Teh", 3_000, "Minuman"));
        return data;
    }

    private static Menu menu(String id, String nama, int harga, String jenis) {
        return new Menu(id, nama, BigDecimal.valueOf(harga), jenis, StatusMenu.TERSEDIA);
    }

    private static String hash(String password) {
        char[] chars = password.toCharArray();
        try {
            return PasswordUtil.hash(chars);
        } finally {
            Arrays.fill(chars, '\0');
        }
    }
}
