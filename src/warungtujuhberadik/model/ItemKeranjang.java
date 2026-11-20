package warungtujuhberadik.model;

import java.math.BigDecimal;

public class ItemKeranjang {
    private final String idMenu;
    private final String namaMenu;
    private final BigDecimal hargaSatuan;
    private int jumlah;

    public ItemKeranjang(String idMenu, String namaMenu, BigDecimal hargaSatuan, int jumlah) {
        if (idMenu == null || namaMenu == null || hargaSatuan == null || jumlah <= 0) {
            throw new IllegalArgumentException("Data item keranjang tidak valid.");
        }
        this.idMenu = idMenu;
        this.namaMenu = namaMenu;
        this.hargaSatuan = hargaSatuan.setScale(0);
        this.jumlah = jumlah;
    }

    public String getIdMenu() { return idMenu; }
    public String getNamaMenu() { return namaMenu; }
    public BigDecimal getHargaSatuan() { return hargaSatuan; }
    public int getJumlah() { return jumlah; }
    public void setJumlah(int jumlah) {
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah harus lebih dari nol.");
        this.jumlah = jumlah;
    }
    public BigDecimal getSubtotal() { return hargaSatuan.multiply(BigDecimal.valueOf(jumlah)).setScale(0); }
}
