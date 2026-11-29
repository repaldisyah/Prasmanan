package warungtujuhberadik.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import javax.swing.JOptionPane;
import warungtujuhberadik.model.Pengguna;
import warungtujuhberadik.model.RingkasanLaporan;
import warungtujuhberadik.service.AuthService;
import warungtujuhberadik.service.LaporanService;
import warungtujuhberadik.util.FormatRupiah;

public final class LaporanPanel extends JPanel {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private final Pengguna pengguna; private final LaporanService service; private final AuthService auth; private final JRadioButton harian=new JRadioButton("Harian",true), bulanan=new JRadioButton("Bulanan"); private final JTextField periode=new JTextField(LocalDate.now().format(FORMAT),12); private final JLabel pendapatan=new JLabel("Rp0"), transaksi=new JLabel("0"), porsi=new JLabel("0"), terlaris=new JLabel("-"); private final DefaultTableModel menuModel=new DefaultTableModel(new Object[]{"Menu","Jumlah","Nilai"},0){public boolean isCellEditable(int r,int c){return false;}}; private final DefaultTableModel trxModel=new DefaultTableModel(new Object[]{"Nomor","Tanggal","Waktu","Kasir","Total"},0){public boolean isCellEditable(int r,int c){return false;}};
    public LaporanPanel(Pengguna pengguna,LaporanService service,AuthService auth){this.pengguna=pengguna;this.service=service;this.auth=auth;setLayout(new BorderLayout(12,12));setBorder(BorderFactory.createEmptyBorder(24,24,24,24));JPanel atas=new JPanel(new BorderLayout());atas.add(Gaya.judul("Laporan Penjualan"),BorderLayout.WEST);JPanel filter=new JPanel(new FlowLayout(FlowLayout.RIGHT));ButtonGroup g=new ButtonGroup();g.add(harian);g.add(bulanan);filter.add(harian);filter.add(bulanan);filter.add(new JLabel("Periode"));filter.add(periode);var tampil=Gaya.utama("Tampilkan");tampil.addActionListener(e->muat());filter.add(tampil);atas.add(filter,BorderLayout.EAST);add(atas,BorderLayout.NORTH);JPanel ringkas=new JPanel(new FlowLayout(FlowLayout.LEFT,18,8));ringkas.add(new JLabel("Pendapatan:"));ringkas.add(pendapatan);ringkas.add(new JLabel("Transaksi:"));ringkas.add(transaksi);ringkas.add(new JLabel("Porsi:"));ringkas.add(porsi);ringkas.add(new JLabel("Menu terlaris:"));ringkas.add(terlaris);JPanel tengah=new JPanel(new BorderLayout(8,8));tengah.add(ringkas,BorderLayout.NORTH);JTable tabel=new JTable(menuModel);Gaya.tabel(tabel);tengah.add(new JScrollPane(tabel),BorderLayout.CENTER);add(tengah,BorderLayout.CENTER);JTable transaksiTabel=new JTable(trxModel);Gaya.tabel(transaksiTabel);transaksiTabel.setPreferredScrollableViewportSize(new java.awt.Dimension(0,120));add(new JScrollPane(transaksiTabel),BorderLayout.SOUTH);muat();}
    private void muat(){try{RingkasanLaporan r;if(harian.isSelected())r=service.laporanHarian(pengguna,LocalDate.parse(periode.getText().trim(),FORMAT));else{String[] bagian=periode.getText().trim().split("-");if(bagian.length!=2)throw new IllegalArgumentException("Bulan harus berformat MM-yyyy.");r=service.laporanBulanan(pengguna,YearMonth.of(Integer.parseInt(bagian[1]),Integer.parseInt(bagian[0])));}pendapatan.setText(FormatRupiah.format(r.totalPendapatan()));transaksi.setText(Integer.toString(r.jumlahTransaksi()));porsi.setText(Integer.toString(r.totalPorsiTerjual()));terlaris.setText(r.menuTerlaris().stream().map(b->b.namaMenu()).reduce((a,b)->a+", "+b).orElse("-"));menuModel.setRowCount(0);r.barisMenu().forEach(b->menuModel.addRow(new Object[]{b.namaMenu(),b.jumlahTerjual(),FormatRupiah.format(b.totalNilai())}));trxModel.setRowCount(0);r.daftarTransaksi().forEach(t->trxModel.addRow(new Object[]{t.getIdTransaksi(),t.getTanggal(),t.getWaktu(),auth.cariNamaPengguna(t.getIdUser()),FormatRupiah.format(t.getTotal())}));}catch(DateTimeParseException|NumberFormatException e){pesan("Periode tidak valid.");}catch(RuntimeException e){pesan(e.getMessage());}}
    private void pesan(String s){JOptionPane.showMessageDialog(this,s,"Validasi",JOptionPane.WARNING_MESSAGE);}
}
