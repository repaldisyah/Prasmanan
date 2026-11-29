package warungtujuhberadik.ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import warungtujuhberadik.model.Pengguna;
import warungtujuhberadik.model.RingkasanLaporan;
import warungtujuhberadik.service.LaporanService;
import warungtujuhberadik.util.FormatRupiah;

public final class DashboardPanel extends JPanel {
    private final Pengguna pengguna; private final LaporanService laporan; private final JLabel pendapatan = new JLabel(); private final JLabel transaksi = new JLabel(); private final JLabel porsi = new JLabel(); private final DefaultTableModel model = new DefaultTableModel(new Object[]{"Menu", "Porsi"}, 0) { public boolean isCellEditable(int r,int c){return false;} };
    public DashboardPanel(Pengguna pengguna, LaporanService laporan) { this.pengguna=pengguna; this.laporan=laporan; setLayout(new BorderLayout(14,14)); setBorder(BorderFactory.createEmptyBorder(24,24,24,24)); add(Gaya.judul("Beranda"), BorderLayout.NORTH); JPanel cards=new JPanel(new GridLayout(1,3,12,12)); cards.add(kartu("Pendapatan hari ini",pendapatan)); cards.add(kartu("Jumlah transaksi",transaksi)); cards.add(kartu("Total porsi",porsi)); add(cards,BorderLayout.CENTER); JTable tabel=new JTable(model); Gaya.tabel(tabel); JPanel bawah=new JPanel(new BorderLayout(0,8)); bawah.add(new JLabel("Menu terlaris hari ini"),BorderLayout.NORTH); bawah.add(new JScrollPane(tabel)); add(bawah,BorderLayout.SOUTH); muatUlang(); }
    private JPanel kartu(String judul,JLabel nilai){ JPanel p=new JPanel(new BorderLayout(4,8)); p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new java.awt.Color(220,225,230)),BorderFactory.createEmptyBorder(14,14,14,14))); p.add(new JLabel(judul),BorderLayout.NORTH); nilai.setFont(nilai.getFont().deriveFont(java.awt.Font.BOLD,22)); p.add(nilai,BorderLayout.CENTER); return p; }
    public void muatUlang(){ RingkasanLaporan r=laporan.laporanHarian(pengguna,LocalDate.now()); pendapatan.setText(FormatRupiah.format(r.totalPendapatan())); transaksi.setText(Integer.toString(r.jumlahTransaksi())); porsi.setText(Integer.toString(r.totalPorsiTerjual())); model.setRowCount(0); r.barisMenu().stream().limit(5).forEach(b->model.addRow(new Object[]{b.namaMenu(),b.jumlahTerjual()})); }
}
