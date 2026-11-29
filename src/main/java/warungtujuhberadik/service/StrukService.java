package warungtujuhberadik.service;

import java.awt.Font;
import java.awt.print.PrinterException;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import javax.swing.JTextArea;
import warungtujuhberadik.model.DetailTransaksi;
import warungtujuhberadik.model.Pembayaran;
import warungtujuhberadik.model.Transaksi;
import warungtujuhberadik.util.FormatRupiah;

public final class StrukService {
    private static final DateTimeFormatter TANGGAL = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter WAKTU = DateTimeFormatter.ofPattern("HH:mm");

    public String buatTeksStruk(Transaksi transaksi, Pembayaran pembayaran, String namaKasir) {
        Objects.requireNonNull(transaksi, "Transaksi wajib diisi.");
        Objects.requireNonNull(pembayaran, "Pembayaran wajib diisi.");
        StringBuilder hasil = new StringBuilder();
        tambahBaris(hasil, "WARUNG PRASMANAN TUJUH BERADIK");
        tambahBaris(hasil, "No      : " + transaksi.getIdTransaksi());
        tambahBaris(hasil, "Tanggal : " + transaksi.getTanggal().format(TANGGAL) + "   Waktu: " + transaksi.getWaktu().format(WAKTU));
        tambahBaris(hasil, "Kasir   : " + (namaKasir == null ? "" : namaKasir));
        tambahBaris(hasil, "----------------------------------------");
        for (DetailTransaksi detail : transaksi.getDetail()) {
            String teks = detail.getNamaMenu() + " " + detail.getJumlah() + " x " + FormatRupiah.format(detail.getHargaSatuan()) + " " + FormatRupiah.format(detail.getSubtotal());
            tambahBaris(hasil, teks);
        }
        tambahBaris(hasil, "----------------------------------------");
        tambahBaris(hasil, "Total   : " + FormatRupiah.format(transaksi.getTotal()));
        tambahBaris(hasil, "Bayar (" + pembayaran.getMetode().getLabel() + ") : " + FormatRupiah.format(pembayaran.getJumlahBayar()));
        if (pembayaran.getMetode().name().equals("TUNAI")) {
            tambahBaris(hasil, "Kembali : " + FormatRupiah.format(pembayaran.getJumlahBayar().subtract(transaksi.getTotal())));
        }
        return hasil.toString();
    }

    public void cetak(String teksStruk) throws PrinterException {
        JTextArea area = new JTextArea(teksStruk);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 10));
        area.print();
    }

    private void tambahBaris(StringBuilder hasil, String teks) {
        hasil.append(potong(teks)).append(System.lineSeparator());
    }

    private String potong(String teks) {
        return teks.length() <= 40 ? teks : teks.substring(0, 40);
    }
}
