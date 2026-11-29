# AGENT GUIDE --- Sistem Informasi Penjualan Warung Prasmanan Tujuh Beradik

> **Acuan utama:** makalah/laporan *Analisis dan Perancangan Sistem
> Informasi Penjualan Warung Prasmanan Tujuh Beradik*.
>
> Dokumen ini menggabungkan kebutuhan makalah dengan panduan
> implementasi Java dan design system. **Makalah menentukan apa yang
> harus dilakukan sistem; bagian design system menentukan bagaimana
> aplikasi terlihat.**

------------------------------------------------------------------------

## 1. Tujuan dan Ruang Lingkup

Aplikasi digunakan untuk membantu penjualan Warung Tujuh Beradik yang
sebelumnya masih menggunakan pencatatan manual dan kalkulator.

Masalah utama yang harus diselesaikan:

-   perhitungan pembayaran otomatis;
-   penyimpanan transaksi secara terstruktur;
-   bukti pembayaran;
-   pencatatan dan pemantauan stok prasmanan;
-   laporan penjualan dan pendapatan;
-   jumlah lauk terjual dan lauk terlaris.

### Dua jenis pelayanan

**1. Prasmanan** - Pelanggan mengambil makanan sendiri. - Pelanggan
menyampaikan jenis dan jumlah lauk kepada kasir. - Transaksi mengurangi
pencatatan stok prasmanan.

**2. Pemesanan melalui kasir** - Pelanggan memilih lauk dari menu. -
Pegawai mengambilkan lauk. - Transaksi **tidak mengurangi stok
prasmanan**.

Pelanggan **bukan pengguna aplikasi**.

------------------------------------------------------------------------

## 2. Aktor

  -----------------------------------------------------------------------
  Aktor                               Tanggung jawab
  ----------------------------------- -----------------------------------
  **Kasir/Pegawai**                   Login, melihat menu, membuat
                                      transaksi, memasukkan jenis/jumlah
                                      lauk, mencatat pembayaran, melihat
                                      riwayat transaksi.

  **Pemilik/Admin**                   Mengelola menu/harga, mencatat stok
                                      awal dan tambahan, memasukkan stok
                                      fisik, melihat riwayat, melihat
                                      laporan penjualan.
  -----------------------------------------------------------------------

------------------------------------------------------------------------

## 3. Kebutuhan Fungsional

**Jangan mengubah penomoran FR. Hanya FR-01 sampai FR-14 yang menjadi
kebutuhan utama.**

  -----------------------------------------------------------------------
  ID                      Kebutuhan               Aktor
  ----------------------- ----------------------- -----------------------
  FR-01                   Login ke sistem         Kasir, Pemilik

  FR-02                   Mengelola data          Pemilik
                          menu/lauk

  FR-03                   Melihat daftar          Kasir
                          menu/lauk

  FR-04                   Membuat transaksi       Kasir
                          penjualan

  FR-05                   Memasukkan jenis dan    Kasir
                          jumlah lauk

  FR-06                   Memilih jenis           Kasir/Sistem
                          pelayanan:
                          prasmanan/pemesanan
                          melalui kasir

  FR-07                   Menghitung total        Sistem
                          pembayaran otomatis

  FR-08                   Mencatat metode         Kasir
                          pembayaran

  FR-09                   Menyimpan transaksi dan Sistem
                          menampilkan bukti
                          pembayaran

  FR-10                   Melihat riwayat         Kasir, Pemilik
                          transaksi

  FR-11                   Mencatat stok awal dan  Pemilik
                          penambahan stok lauk
                          prasmanan

  FR-12                   Mengurangi stok         Sistem
                          prasmanan berdasarkan
                          penjualan tercatat

  FR-13                   Memasukkan stok fisik   Pemilik/Sistem
                          akhir dan menampilkan
                          selisih stok prasmanan

  FR-14                   Melihat laporan         Pemilik
                          penjualan, pendapatan,
                          jumlah lauk terjual,
                          dan lauk terlaris
  -----------------------------------------------------------------------

### Non-fungsional

-   **Usability:** mudah dan cepat digunakan kasir.
-   **Performance:** perhitungan total cepat.
-   **Security:** login dan pembatasan hak akses.
-   **Availability:** digunakan pada komputer desktop.
-   **Data Integrity:** data transaksi, menu, harga, dan stok tersimpan
    konsisten.

------------------------------------------------------------------------

## 4. Alur Transaksi

``` text
Login
  ↓
Buat Transaksi
  ↓
Pilih jenis pelayanan
  ↓
Masukkan jenis + jumlah lauk
  ↓
Hitung subtotal
  ↓
Hitung total
  ↓
Pilih Tunai / QRIS
  ↓
Konfirmasi pembayaran
  ↓
Simpan transaksi
  ↓
Jika PRASMANAN → update stok
  ↓
Tampilkan bukti pembayaran
```

### Aturan penting

-   Minimal satu item.
-   Jumlah harus lebih dari 0.
-   Menu tidak tersedia tidak boleh dipilih.
-   Total = jumlah seluruh subtotal.
-   Pembayaran tunai yang kurang tidak dapat disimpan.
-   QRIS hanya dicatat sebagai metode pembayaran yang dikonfirmasi
    kasir; **tidak perlu payment gateway**.
-   Transaksi pemesanan melalui kasir tidak mengurangi stok prasmanan.
-   Setelah transaksi tersimpan, tampilkan bukti pembayaran.

------------------------------------------------------------------------

## 5. Class Utama

Makalah menetapkan **7 class utama**.

### `User`

Atribut:

``` text
idUser
username
password
nama
role
```

Method:

``` text
login()
logout()
```

Role: `KASIR`, `PEMILIK`.

### `Menu`

Atribut:

``` text
idMenu
namaMenu
harga
jenisMenu
status
```

Method:

``` text
tambahMenu()
ubahMenu()
hapusMenu()
lihatMenu()
```

### `Transaksi`

Atribut:

``` text
idTransaksi
tanggal
waktu
jenisPelayanan
total
status
```

Method:

``` text
buatTransaksi()
pilihJenisPelayanan()
hitungTotal()
simpanTransaksi()
```

`jenisPelayanan`:

``` text
PRASMANAN
PEMESANAN_MELALUI_KASIR
```

### `DetailTransaksi`

Atribut:

``` text
idDetail
jumlah
harga
subtotal
```

Method:

``` text
hitungSubtotal()
```

Rumus:

``` text
subtotal = jumlah × harga
total = Σ subtotal
```

### `Pembayaran`

Atribut:

``` text
idPembayaran
metodePembayaran
jumlahBayar
tanggalPembayaran
statusPembayaran
```

Method:

``` text
catatPembayaran()
validasiPembayaran()
```

Metode:

``` text
TUNAI
QRIS
```

### `StokPrasmanan`

Atribut:

``` text
idStok
idMenu
tanggal
stokAwal
stokTambahan
jumlahTerjual
stokFisikAkhir
selisih
```

Method:

``` text
catatStokAwal()
tambahStok()
hitungJumlahTerjual()
hitungSelisih()
```

**Class ini wajib ada.** Stok hanya berubah untuk transaksi prasmanan.

### `LaporanPenjualan`

Atribut:

``` text
periodeAwal
periodeAkhir
totalPendapatan
jumlahTransaksi
```

Method:

``` text
laporanHarian()
laporanBulanan()
hitungPendapatan()
hitungJumlahLaukTerjual()
tampilkanLaukTerlaris()
```

------------------------------------------------------------------------

## 6. Relasi Class

Gunakan relasi berikut sesuai Bab IV:

``` text
User 1 ───── 0..* Transaksi

Transaksi 1 ───── 1..* DetailTransaksi

Menu 1 ───── 0..* DetailTransaksi

Transaksi 1 ───── 1 Pembayaran

Menu 1 ───── 0..* StokPrasmanan
```

### Interaksi utama

1.  `User` melakukan login.
2.  `Transaksi` mengambil menu/harga dari `Menu`.
3.  `DetailTransaksi` menyimpan item, jumlah, harga, subtotal.
4.  `Transaksi` menghitung total.
5.  `Pembayaran` mencatat dan memvalidasi pembayaran.
6.  `Transaksi` disimpan.
7.  Jika prasmanan, `StokPrasmanan` diperbarui.
8.  `LaporanPenjualan` membaca transaksi/detail untuk menghasilkan
    laporan.

------------------------------------------------------------------------

## 7. Pemetaan Use Case → Class

  -----------------------------------------------------------------------
  Use Case                            Class
  ----------------------------------- -----------------------------------
  Login                               User

  Mengelola Menu                      User, Menu

  Melihat Menu                        Menu

  Membuat Transaksi                   User, Transaksi, Menu,
                                      DetailTransaksi, Pembayaran

  Menghitung Total                    Transaksi, DetailTransaksi, Menu

  Mencatat Pembayaran                 Transaksi, Pembayaran

  Riwayat Transaksi                   User, Transaksi

  Mengelola Stok Prasmanan            User, StokPrasmanan, Menu

  Memperbarui Stok                    Transaksi, DetailTransaksi,
                                      StokPrasmanan

  Memeriksa Selisih Stok              User, StokPrasmanan

  Laporan Penjualan                   LaporanPenjualan, Transaksi,
                                      DetailTransaksi

  Pendapatan                          LaporanPenjualan, Transaksi

  Jumlah Lauk Terjual                 LaporanPenjualan, DetailTransaksi

  Lauk Terlaris                       LaporanPenjualan, DetailTransaksi,
                                      Menu
  -----------------------------------------------------------------------

------------------------------------------------------------------------

## 8. Teknologi dan Struktur Java

Implementasi tetap berupa **aplikasi desktop Java**.

Rekomendasi: - Java 17/21. - Java Swing. - Maven. - SQLite. - JUnit
untuk pengujian. - FlatLaf boleh digunakan sebagai styling tambahan,
tetapi bukan syarat fungsional.

Struktur sederhana:

``` text
src/
├── main/java/
│   └── warungtujuhberadik/
│       ├── model/
│       ├── dao/
│       ├── service/
│       ├── view/
│       ├── config/
│       └── util/
└── test/java/
```

Aturan: - `model` → objek/data. - `dao` → akses database. - `service` →
aturan bisnis. - `view` → Swing UI. - `config` → konfigurasi seperti
palet warna. - `util` → utilitas umum. - UI tidak menulis SQL
langsung. - Perhitungan transaksi tidak ditempatkan di class UI.

------------------------------------------------------------------------

# 9. Design System --- Java Desktop

## 9.1 Konsep Visual

**Padang Modern --- Clean, Warm, Efficient.**

Karakter: - bersih; - hangat; - mudah dibaca; - desktop-first; - fokus
pada transaksi, harga, jumlah, total, dan status; - tidak seperti
aplikasi delivery/mobile.

Struktur umum:

``` text
Sidebar | Top Bar
        |-------------------------
        |       Area Konten
        |       Judul
        |       Form / Filter
        |       Tabel / Ringkasan
```

Gunakan: - `JFrame` untuk jendela; - `JPanel` untuk panel; -
`BorderLayout` untuk kerangka; - `CardLayout` untuk perpindahan
halaman; - `JTable + JScrollPane` untuk data; - `JTextField`,
`JPasswordField`, `JComboBox`, `JSpinner` untuk input; -
`JRadioButton + ButtonGroup` untuk pembayaran; - `JOptionPane/JDialog`
untuk konfirmasi/detail.

Ukuran: - awal: **1366 × 768 px**; - minimum: sekitar **1100 × 700
px**; - sidebar: **210--230 px**; - top bar: **58--68 px**; - padding
konten: **20--28 px**; - tombol: **40--44 px**; - baris tabel: **36--42
px**.

Jangan gunakan `null layout` atau `setBounds()` untuk layout utama.

------------------------------------------------------------------------

## 9.2 Palet Warna

  Nama            HEX         Penggunaan
  --------------- ----------- ----------------------------
  Putih           `#FFFFFF`   Background/panel utama
  Emas            `#E9B949`   Highlight dan item aktif
  Merah cabai     `#A83226`   Tombol utama dan identitas
  Hijau daun      `#527A3B`   Berhasil/tersedia
  Oranye rempah   `#D98236`   Peringatan
  Cokelat kayu    `#79513A`   Sidebar dan header tabel
  Latar area      `#F7F5F1`   Background area kerja
  Teks utama      `#2F2925`   Teks utama
  Teks sekunder   `#756B64`   Keterangan
  Border          `#E5DED7`   Border/pemisah
  Disabled        `#BDB6AF`   Kontrol nonaktif

### Aturan warna

-   Putih menjadi warna permukaan dominan.
-   Merah `#A83226` = aksi utama seperti **Login** dan **Simpan
    Transaksi**.
-   Cokelat `#79513A` = sidebar/header tabel.
-   Emas `#E9B949` = highlight.
-   Hijau `#527A3B` = status positif.
-   Oranye `#D98236` = warning.
-   Gunakan teks status, jangan hanya mengandalkan warna.

------------------------------------------------------------------------

## 9.3 Tipografi

Gunakan `Arial` atau `SansSerif`.

  Elemen                           Ukuran
  ---------------------- ----------------
  Judul aplikasi/login     24--28 pt bold
  Judul halaman            21--24 pt bold
  Judul bagian             15--17 pt bold
  Isi                           13--14 pt
  Label                         12--13 pt
  Keterangan                    11--12 pt
  Total transaksi          24--30 pt bold

------------------------------------------------------------------------

# 10. Format Halaman

## Login

-   Nama Warung Tujuh Beradik.
-   Username.
-   Password.
-   Tombol Login.
-   Pesan error bila gagal.
-   Kasir → Transaksi.
-   Pemilik → Dashboard.

## Dashboard Pemilik

Tampilkan ringkasan: - pendapatan hari ini; - jumlah transaksi; - jumlah
lauk terjual/lauk terlaris.

Tidak perlu grafik atau dekorasi yang tidak dibutuhkan.

## Menu

Pemilik: - tambah; - ubah; - hapus/ubah status; - lihat harga dan
status.

Kasir: - hanya melihat daftar menu.

Kolom minimal:

``` text
ID | Nama | Jenis | Harga | Status
```

## Transaksi

Ini halaman paling penting.

Layout:

``` text
┌──────────────────────────┬──────────────────────┐
│ Jenis Pelayanan          │ Ringkasan Pembayaran │
│ Daftar Menu              │ Total                │
│ Item + jumlah            │ Metode Tunai/QRIS   │
│                          │ Jumlah Bayar         │
│ [Tambah Item]            │ [Simpan Transaksi]   │
└──────────────────────────┴──────────────────────┘
```

Wajib terlihat: - jenis pelayanan; - menu; - jumlah; - subtotal; -
total; - metode pembayaran; - tombol Simpan Transaksi.

Total harus menjadi informasi paling menonjol di area pembayaran.

## Riwayat

Kolom minimal:

``` text
Tanggal | Waktu | Jenis Pelayanan | Total | Status | Detail
```

Kasir dan Pemilik dapat melihat.

## Stok Prasmanan

Khusus Pemilik:

``` text
Tanggal | Menu | Stok Awal | Tambahan |
Terjual | Stok Fisik Akhir | Selisih
```

Harus dapat membandingkan stok menurut catatan dengan stok fisik.

## Laporan

Khusus Pemilik:

-   laporan harian;
-   laporan bulanan;
-   total pendapatan;
-   jumlah transaksi;
-   jumlah lauk terjual;
-   lauk terlaris.

**Tidak ada laporan laba/rugi.**

------------------------------------------------------------------------

# 11. `PaletWarna.java`

Gunakan satu class terpusat:

``` java
package warungtujuhberadik.config;

import java.awt.Color;

public final class PaletWarna {
    private PaletWarna() {}

    public static final Color PUTIH = Color.decode("#FFFFFF");
    public static final Color EMAS = Color.decode("#E9B949");
    public static final Color MERAH_CABAI = Color.decode("#A83226");
    public static final Color HIJAU_DAUN = Color.decode("#527A3B");
    public static final Color ORANYE_REMPAH = Color.decode("#D98236");
    public static final Color COKELAT_KAYU = Color.decode("#79513A");

    public static final Color LATAR_AREA = Color.decode("#F7F5F1");
    public static final Color TEKS_UTAMA = Color.decode("#2F2925");
    public static final Color TEKS_SEKUNDER = Color.decode("#756B64");
    public static final Color BORDER = Color.decode("#E5DED7");
}
```

Jangan menulis kode HEX yang sama berulang-ulang di banyak class.

------------------------------------------------------------------------

# 12. Navigasi dan Hak Akses

Gunakan `MainFrame` dengan `CardLayout`.

``` text
MainFrame
├── Sidebar
├── TopBar
└── Content (CardLayout)
    ├── Dashboard
    ├── Transaksi
    ├── Menu
    ├── Riwayat
    ├── StokPrasmanan
    └── Laporan
```

Navigasi:

  Halaman           Kasir   Pemilik
  ---------------- ------- ----------
  Dashboard         Tidak      Ya
  Transaksi          Ya     Opsional
  Menu              Lihat    Kelola
  Riwayat            Ya        Ya
  Stok Prasmanan    Tidak      Ya
  Laporan           Tidak      Ya
  Logout             Ya        Ya

Hak akses harus diperiksa oleh service, bukan hanya dengan
menyembunyikan tombol.

------------------------------------------------------------------------

# 13. Batasan Sistem

Hal berikut **bukan kebutuhan utama** karena tidak ditetapkan dalam
makalah:

-   laba/rugi;
-   input biaya operasional;
-   supplier;
-   pelanggan/login pelanggan;
-   aplikasi mobile;
-   sistem cloud;
-   multi-cabang;
-   payment gateway;
-   promosi/diskon;
-   inventori umum di luar stok prasmanan;
-   export Excel/PDF sebagai kewajiban.

Jika dikembangkan kemudian, perlakukan sebagai fitur tambahan dan jangan
mengubah FR utama.

**Laba/rugi secara khusus tidak dihitung** karena data biaya bahan
makanan dan operasional belum tersedia. Sistem hanya menghasilkan
penjualan dan pendapatan.

------------------------------------------------------------------------

# 14. Pengujian Minimum

Uji minimal:

  Pengujian                 Hasil
  ------------------------- --------------------------------------
  Subtotal                  jumlah × harga
  Total                     Σ subtotal
  Banyak jenis lauk         Semua detail tersimpan
  Prasmanan                 Stok berkurang
  Pemesanan melalui kasir   Stok prasmanan tidak berubah
  Tunai kurang              Transaksi ditolak
  Tunai sesuai/lebih        Transaksi dapat disimpan
  QRIS                      Tersimpan setelah dikonfirmasi
  Stok                      awal + tambahan − terjual
  Selisih                   Catatan dibanding stok fisik
  Pendapatan                Total penjualan periode
  Lauk terjual              Jumlah dari detail transaksi
  Lauk terlaris             Jumlah tertinggi
  Hak akses                 Kasir tidak mengelola fungsi Pemilik

------------------------------------------------------------------------

# 15. Checklist Selesai

-   [ ] Login Kasir dan Pemilik.
-   [ ] Pemilik dapat mengelola menu.
-   [ ] Kasir dapat melihat menu.
-   [ ] Kasir dapat membuat transaksi.
-   [ ] Dua jenis pelayanan tersedia.
-   [ ] Jenis dan jumlah lauk dapat dimasukkan.
-   [ ] Subtotal dan total otomatis.
-   [ ] Tunai dan QRIS tersedia.
-   [ ] Transaksi tersimpan.
-   [ ] Bukti pembayaran ditampilkan.
-   [ ] Riwayat transaksi tersedia.
-   [ ] Stok awal/tambahan dapat dicatat.
-   [ ] Transaksi prasmanan mengurangi stok.
-   [ ] Pemesanan melalui kasir tidak mengurangi stok prasmanan.
-   [ ] Stok fisik dan selisih dapat dicatat.
-   [ ] Laporan penjualan tersedia.
-   [ ] Pendapatan, jumlah lauk terjual, dan lauk terlaris tersedia.
-   [ ] Tidak ada laba/rugi sebagai fitur wajib.
-   [ ] UI mengikuti palet warna dan layout pada dokumen ini.

------------------------------------------------------------------------

# 16. Aturan Utama untuk AI Coding Agent

1.  **Makalah adalah sumber utama kebutuhan.**
2.  Gunakan hanya **FR-01 sampai FR-14**.
3.  Pertahankan 7 class utama dari Bab IV.
4.  Jangan menghilangkan `StokPrasmanan`.
5.  Pertahankan dua jenis pelayanan.
6.  Hanya transaksi **prasmanan** yang mempengaruhi stok prasmanan.
7.  Jangan menjadikan laba/rugi sebagai fitur inti.
8.  UI harus mengikuti design system pada dokumen ini.
9.  Gunakan `PaletWarna` untuk warna aplikasi.
10. Jangan mengubah aplikasi menjadi web/mobile.
11. Jangan menambahkan fitur di luar makalah sebagai kebutuhan wajib.
12. Jika ada detail teknis yang tidak ditentukan makalah, pilih solusi
    sederhana, konsisten, dan mudah dipahami mahasiswa.
13. Jika implementasi lama bertentangan dengan makalah, **makalah
    menjadi acuan utama**.

------------------------------------------------------------------------

## Menjalankan Proyek

Proyek menggunakan Maven dan Java 17 atau lebih baru. Dari folder root:

```powershell
mvn test
mvn exec:java
```

Akun demo di database:

- Admin: `admin` / `admin123`
- Kasir: `kasir` / `kasir123`

Jalankan proyek dari folder root agar database SQLite dan gambar latar dapat
ditemukan. Halaman login sudah memakai akun database; halaman menu, transaksi,
riwayat, stok, dan laporan masih berupa tampilan awal dan belum seluruhnya
terhubung ke operasi database.