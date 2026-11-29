package warungtujuhberadik.ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.Font;
import java.math.BigDecimal;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import warungtujuhberadik.config.Konfigurasi;
import warungtujuhberadik.model.ItemKeranjang;
import warungtujuhberadik.model.Keranjang;
import warungtujuhberadik.model.Menu;
import warungtujuhberadik.model.MetodePembayaran;
import warungtujuhberadik.model.Pengguna;
import warungtujuhberadik.service.MenuService;
import warungtujuhberadik.service.StrukService;
import warungtujuhberadik.service.TransaksiService;
import warungtujuhberadik.util.FormatRupiah;

public final class TransaksiPanel extends JPanel {
    private final Pengguna pengguna; private final MenuService menuService; private final TransaksiService transaksiService; private final StrukService strukService; private Keranjang keranjang=new Keranjang(); private boolean sedangSimpan;
    private final JComboBox<Menu> menu=new JComboBox<>(); private final JSpinner jumlah=new JSpinner(new SpinnerNumberModel(1,1,999,1)); private final JTextField bayar=new JTextField(); private final JLabel total=new JLabel("Rp0"), kembali=new JLabel("Rp0"); private final JRadioButton tunai=new JRadioButton("Tunai",true), qris=new JRadioButton("QRIS/e-wallet"); private final JButton simpan=Gaya.utama("Simpan Transaksi"); private final DefaultTableModel model=new DefaultTableModel(new Object[]{"Menu","Harga","Jumlah","Subtotal"},0){public boolean isCellEditable(int r,int c){return false;}}; private final JTable tabel=new JTable(model);
    public TransaksiPanel(Pengguna pengguna,MenuService menuService,TransaksiService transaksiService,StrukService strukService){this.pengguna=pengguna;this.menuService=menuService;this.transaksiService=transaksiService;this.strukService=strukService;setLayout(new BorderLayout(12,12));setBorder(BorderFactory.createEmptyBorder(24,24,24,24));add(Gaya.judul("Transaksi Penjualan"),BorderLayout.NORTH);Gaya.input(menu);Gaya.input(jumlah);Gaya.input(bayar);JPanel kiri=new JPanel(new BorderLayout(8,8));JPanel input=new JPanel();input.add(new JLabel("Menu"));input.add(menu);input.add(new JLabel("Jumlah"));input.add(jumlah);JButton tambah=Gaya.aksen("Tambah Item");tambah.addActionListener(e->tambah());input.add(tambah);kiri.add(input,BorderLayout.NORTH);Gaya.tabel(tabel);kiri.add(Gaya.gulir(tabel),BorderLayout.CENTER);JPanel edit=new JPanel();JButton ubah=Gaya.sekunder("Ubah Jumlah"),hapus=Gaya.hapus("Hapus Item");ubah.addActionListener(e->ubah());hapus.addActionListener(e->hapus());edit.add(ubah);edit.add(hapus);kiri.add(edit,BorderLayout.SOUTH);add(kiri,BorderLayout.CENTER);add(pembayaran(),BorderLayout.EAST);muatMenu();segarkan();}
    private JPanel pembayaran(){JPanel p=new JPanel(new GridLayout(0,1,8,8));p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Konfigurasi.BORDER),BorderFactory.createEmptyBorder(10,10,10,10)));JLabel judul=new JLabel("Pembayaran");judul.setFont(judul.getFont().deriveFont(Font.BOLD));p.add(judul);total.setFont(total.getFont().deriveFont(Font.BOLD,24));p.add(new JLabel("Total"));p.add(total);ButtonGroup g=new ButtonGroup();g.add(tunai);g.add(qris);p.add(tunai);p.add(qris);p.add(new JLabel("Jumlah bayar"));p.add(bayar);p.add(new JLabel("Kembalian"));p.add(kembali);qris.addActionListener(e->segarkan());tunai.addActionListener(e->segarkan());simpan.addActionListener(e->simpan());p.add(simpan);JButton batal=Gaya.sekunder("Batal");batal.addActionListener(e->batal());p.add(batal);p.setPreferredSize(new java.awt.Dimension(240,0));return p;}
    public void muatUlang(){muatMenu();}
    private void muatMenu(){menu.removeAllItems();for(Menu m:menuService.daftarMenuTersedia())menu.addItem(m);menu.setRenderer(new javax.swing.DefaultListCellRenderer(){public java.awt.Component getListCellRendererComponent(javax.swing.JList<?> l,Object v,int i,boolean s,boolean f){super.getListCellRendererComponent(l,v,i,s,f);if(v instanceof Menu m)setText(m.getNamaMenu()+" - "+FormatRupiah.format(m.getHarga()));return this;}});}
    private void tambah(){try{keranjang.tambahItem((Menu)menu.getSelectedItem(),(Integer)jumlah.getValue());segarkan();}catch(RuntimeException e){pesan(e.getMessage());}}
    private ItemKeranjang item(){int r=tabel.getSelectedRow();if(r<0)return null;return keranjang.getItem().get(tabel.convertRowIndexToModel(r));}
    private void ubah(){ItemKeranjang i=item();if(i==null){pesan("Pilih item terlebih dahulu.");return;}String s=JOptionPane.showInputDialog(this,"Jumlah baru",i.getJumlah());if(s==null)return;try{keranjang.ubahJumlah(i.getIdMenu(),Integer.parseInt(s.trim()));segarkan();}catch(RuntimeException e){pesan(e.getMessage());}}
    private void hapus(){ItemKeranjang i=item();if(i!=null){keranjang.hapusItem(i.getIdMenu());segarkan();}}
    private void segarkan(){total.setText(FormatRupiah.format(keranjang.hitungTotal()));if(qris.isSelected()){bayar.setText(keranjang.hitungTotal().toPlainString());bayar.setEditable(false);}else bayar.setEditable(true);try{kembali.setText(FormatRupiah.format(new BigDecimal(bayar.getText().trim()).subtract(keranjang.hitungTotal())));}catch(Exception e){kembali.setText("Rp0");}model.setRowCount(0);for(ItemKeranjang i:keranjang.getItem())model.addRow(new Object[]{i.getNamaMenu(),FormatRupiah.format(i.getHargaSatuan()),i.getJumlah(),FormatRupiah.format(i.getSubtotal())});simpan.setEnabled(!keranjang.isKosong()&&!sedangSimpan);}
    private void simpan(){if(sedangSimpan)return;try{MetodePembayaran metode=qris.isSelected()?MetodePembayaran.QRIS_EWALLET:MetodePembayaran.TUNAI;BigDecimal nilai=new BigDecimal(bayar.getText().trim());if(nilai.scale()>0||nilai.compareTo(BigDecimal.ZERO)<0)throw new IllegalArgumentException("Jumlah bayar harus bilangan rupiah tidak negatif.");if(metode==MetodePembayaran.TUNAI&&nilai.compareTo(keranjang.hitungTotal())<0)throw new IllegalArgumentException("Jumlah bayar kurang dari total.");if(metode==MetodePembayaran.QRIS_EWALLET&&JOptionPane.showConfirmDialog(this,"Pembayaran sudah diterima?","Konfirmasi",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;sedangSimpan=true;segarkan();var t=transaksiService.simpanTransaksi(pengguna,keranjang,metode,nilai);String teks=strukService.buatTeksStruk(t,transaksiService.cariPembayaran(t.getIdTransaksi()),pengguna.getNama());struk(teks);keranjang=new Keranjang();muatMenu();segarkan();}catch(NumberFormatException e){pesan("Jumlah bayar harus berupa angka.");}catch(RuntimeException e){pesan(e.getMessage());}finally{sedangSimpan=false;segarkan();}}
    private void struk(String teks){JTextArea area=new JTextArea(teks);area.setEditable(false);area.setFont(new Font(Font.MONOSPACED,Font.PLAIN,12));JDialog d=new JDialog(javax.swing.SwingUtilities.getWindowAncestor(this));d.setTitle("Struk");d.setModal(true);d.setLayout(new BorderLayout(8,8));d.add(new JScrollPane(area),BorderLayout.CENTER);JPanel aksi=new JPanel();JButton cetak=Gaya.utama("Cetak");cetak.addActionListener(e->{try{strukService.cetak(teks);}catch(java.awt.print.PrinterException ex){pesan("Struk tidak dapat dicetak: "+ex.getMessage());}});aksi.add(cetak);JButton tutup=Gaya.sekunder("Tutup");tutup.addActionListener(e->d.dispose());aksi.add(tutup);d.add(aksi,BorderLayout.SOUTH);d.setSize(470,500);d.setLocationRelativeTo(this);d.setVisible(true);}
    private void batal(){if(!keranjang.isKosong()&&JOptionPane.showConfirmDialog(this,"Kosongkan keranjang?","Konfirmasi",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;keranjang=new Keranjang();segarkan();}
    private void pesan(String s){JOptionPane.showMessageDialog(this,s,"Validasi",JOptionPane.WARNING_MESSAGE);}
}
