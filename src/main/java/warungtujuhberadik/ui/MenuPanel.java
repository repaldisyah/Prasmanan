package warungtujuhberadik.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import warungtujuhberadik.model.Menu;
import warungtujuhberadik.model.Pengguna;
import warungtujuhberadik.model.Peran;
import warungtujuhberadik.model.StatusMenu;
import warungtujuhberadik.service.MenuService;
import warungtujuhberadik.util.FormatRupiah;

public final class MenuPanel extends JPanel {
    private final Pengguna pengguna; private final MenuService service; private final JTextField cari=new JTextField(18); private final DefaultTableModel model=new DefaultTableModel(new Object[]{"ID","Nama","Jenis","Harga","Status"},0){public boolean isCellEditable(int r,int c){return false;}}; private List<Menu> daftar=List.of(); private final JTable tabel=new JTable(model);
    public MenuPanel(Pengguna pengguna,MenuService service){this.pengguna=pengguna;this.service=service;setLayout(new BorderLayout(12,12));setBorder(BorderFactory.createEmptyBorder(24,24,24,24));Gaya.input(cari);JPanel atas=new JPanel(new BorderLayout());atas.add(Gaya.judul("Daftar Menu"),BorderLayout.WEST);JPanel cariPanel=new JPanel(new FlowLayout(FlowLayout.RIGHT));cariPanel.add(new JLabel("Cari"));cariPanel.add(cari);var tombolCari=Gaya.aksen("Cari");tombolCari.addActionListener(e->muat(cari.getText()));cariPanel.add(tombolCari);atas.add(cariPanel,BorderLayout.EAST);add(atas,BorderLayout.NORTH);Gaya.tabel(tabel);add(Gaya.gulir(tabel),BorderLayout.CENTER);JPanel aksi=new JPanel(new FlowLayout(FlowLayout.LEFT));if(pengguna.getPeran()==Peran.ADMIN){var tambah=Gaya.utama("Tambah");tambah.addActionListener(e->dialog(null));var ubah=Gaya.sekunder("Ubah");ubah.addActionListener(e->ubah());var hapus=Gaya.hapus("Hapus");hapus.addActionListener(e->hapus());aksi.add(tambah);aksi.add(ubah);aksi.add(hapus);}add(aksi,BorderLayout.SOUTH);muat("");}
    private void muat(String kata){daftar=kata==null||kata.isBlank()?service.daftarMenu(pengguna):service.cariMenu(pengguna,kata);model.setRowCount(0);daftar.forEach(m->model.addRow(new Object[]{m.getIdMenu(),m.getNamaMenu(),m.getJenisMenu(),FormatRupiah.format(m.getHarga()),m.getStatus().getLabel()}));}
    private Menu terpilih(){int row=tabel.getSelectedRow();return row<0?null:daftar.get(tabel.convertRowIndexToModel(row));}
    private void ubah(){Menu m=terpilih();if(m==null){pesan("Pilih menu terlebih dahulu.");return;}dialog(m);}
    private void hapus(){Menu m=terpilih();if(m==null){pesan("Pilih menu terlebih dahulu.");return;}if(JOptionPane.showConfirmDialog(this,"Nonaktifkan/hapus "+m.getNamaMenu()+"?","Konfirmasi",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;try{service.hapusMenu(pengguna,m.getIdMenu());muat("");}catch(RuntimeException e){pesan(e.getMessage());}}
    private void dialog(Menu lama){JTextField nama=new JTextField(lama==null?"":lama.getNamaMenu(),18),harga=new JTextField(lama==null?"":lama.getHarga().toPlainString(),18);JComboBox<String> jenis=new JComboBox<>(new String[]{"Lauk","Nasi","Minuman","Lainnya"});if(lama!=null)jenis.setSelectedItem(lama.getJenisMenu());JComboBox<StatusMenu> status=new JComboBox<>(StatusMenu.values());if(lama!=null)status.setSelectedItem(lama.getStatus());Gaya.input(nama);Gaya.input(harga);Gaya.input(jenis);Gaya.input(status);JPanel p=new JPanel(new java.awt.GridLayout(0,2,8,8));p.add(new JLabel("Nama"));p.add(nama);p.add(new JLabel("Jenis"));p.add(jenis);p.add(new JLabel("Harga"));p.add(harga);p.add(new JLabel("Status"));p.add(status);if(JOptionPane.showConfirmDialog(this,p,lama==null?"Tambah Menu":"Ubah Menu",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;try{BigDecimal nilai=new BigDecimal(harga.getText().trim().replace(".",""));if(lama==null)service.tambahMenu(pengguna,nama.getText(),(String)jenis.getSelectedItem(),nilai,(StatusMenu)status.getSelectedItem());else service.ubahMenu(pengguna,lama.getIdMenu(),nama.getText(),(String)jenis.getSelectedItem(),nilai,(StatusMenu)status.getSelectedItem());muat("");}catch(RuntimeException e){pesan(e.getMessage());}}
    private void pesan(String s){JOptionPane.showMessageDialog(this,s,"Validasi",JOptionPane.WARNING_MESSAGE);}
}
