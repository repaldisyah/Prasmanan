package warungtujuhberadik.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import warungtujuhberadik.model.Pembayaran;
import warungtujuhberadik.model.Pengguna;
import warungtujuhberadik.model.Transaksi;
import warungtujuhberadik.service.AuthService;
import warungtujuhberadik.service.StrukService;
import warungtujuhberadik.service.TransaksiService;
import warungtujuhberadik.util.FormatRupiah;

public final class RiwayatPanel extends JPanel {
    private static final DateTimeFormatter TANGGAL = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private final Pengguna pengguna; private final TransaksiService service; private final AuthService auth; private final StrukService struk;
    private final JTextField nomor = new JTextField(16), tanggal = new JTextField(10);
    private final DefaultTableModel model = new DefaultTableModel(new Object[]{"Nomor","Tanggal","Waktu","Kasir","Total"},0){public boolean isCellEditable(int r,int c){return false;}};
    private final JTable tabel = new JTable(model); private List<Transaksi> daftar = List.of();
    public RiwayatPanel(Pengguna pengguna, TransaksiService service, AuthService auth, StrukService struk) {
        this.pengguna=pengguna; this.service=service; this.auth=auth; this.struk=struk; setLayout(new BorderLayout(12,12)); setBorder(BorderFactory.createEmptyBorder(24,24,24,24)); Gaya.input(nomor); Gaya.input(tanggal);
        JPanel atas=new JPanel(new BorderLayout()); atas.add(Gaya.judul("Riwayat Transaksi"),BorderLayout.WEST); JPanel filter=new JPanel(new FlowLayout(FlowLayout.RIGHT)); filter.add(new JLabel("Nomor"));filter.add(nomor);filter.add(new JLabel("Tanggal"));filter.add(tanggal);var cari=Gaya.aksen("Cari");cari.addActionListener(e->cari());filter.add(cari);atas.add(filter,BorderLayout.EAST);add(atas,BorderLayout.NORTH);Gaya.tabel(tabel);add(Gaya.gulir(tabel),BorderLayout.CENTER);var detail=Gaya.utama("Detail");detail.addActionListener(e->detail());JPanel bawah=new JPanel(new FlowLayout(FlowLayout.LEFT));bawah.add(detail);add(bawah,BorderLayout.SOUTH);muatUlang();
    }
    public void muatUlang(){daftar=service.riwayat(pengguna);tampilkan();}
    private void cari(){try{String s=tanggal.getText().trim();LocalDate d=s.isEmpty()?null:LocalDate.parse(s,TANGGAL);daftar=service.cariRiwayat(pengguna,nomor.getText(),d);tampilkan();}catch(DateTimeParseException e){pesan("Tanggal harus berformat dd-MM-yyyy.");}}
    private void tampilkan(){model.setRowCount(0);for(Transaksi t:daftar)model.addRow(new Object[]{t.getIdTransaksi(),t.getTanggal().format(TANGGAL),t.getWaktu(),auth.cariNamaPengguna(t.getIdUser()),FormatRupiah.format(t.getTotal())});}
    private Transaksi pilihan(){int r=tabel.getSelectedRow();return r<0?null:daftar.get(tabel.convertRowIndexToModel(r));}
    private void detail(){
        Transaksi t=pilihan();
        if(t==null){pesan("Pilih transaksi terlebih dahulu.");return;}
        Pembayaran p=service.cariPembayaran(t.getIdTransaksi());
        String teks=struk.buatTeksStruk(t,p,auth.cariNamaPengguna(t.getIdUser()));
        javax.swing.JTextArea area=new javax.swing.JTextArea(teks);
        area.setEditable(false);
        area.setFont(new java.awt.Font(java.awt.Font.MONOSPACED,java.awt.Font.PLAIN,12));
        javax.swing.JDialog dialog=new javax.swing.JDialog(javax.swing.SwingUtilities.getWindowAncestor(this));
        dialog.setTitle("Detail " + t.getIdTransaksi()); dialog.setModal(true); dialog.setLayout(new BorderLayout(8,8));
        dialog.add(new JScrollPane(area),BorderLayout.CENTER);
        JPanel aksi=new JPanel(new FlowLayout(FlowLayout.RIGHT));
        var cetak=Gaya.utama("Cetak Ulang");
        cetak.addActionListener(e->{try{struk.cetak(teks);}catch(java.awt.print.PrinterException ex){pesan("Struk tidak dapat dicetak: "+ex.getMessage());}});
        var tutup=Gaya.sekunder("Tutup"); tutup.addActionListener(e->dialog.dispose()); aksi.add(cetak); aksi.add(tutup); dialog.add(aksi,BorderLayout.SOUTH);
        dialog.setSize(470,500); dialog.setLocationRelativeTo(this); dialog.setVisible(true);
    }
    private void pesan(String s){JOptionPane.showMessageDialog(this,s,"Validasi",JOptionPane.WARNING_MESSAGE);}
}
