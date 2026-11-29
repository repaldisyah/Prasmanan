# Sistem Informasi Warung Tujuh Beradik

Aplikasi kasir desktop Java Swing untuk Warung Prasmanan Tujuh Beradik. Aplikasi mencatat menu, transaksi, pembayaran, riwayat, struk, dan laporan penjualan.

## Teknologi

- Java 17 atau lebih baru
- Java Swing dan class bawaan JDK
- Maven
- Java Serialization untuk satu file lokal `data/warung.dat`
- JUnit 5 untuk pengujian

Tidak ada SQLite, FlatLaf, payment gateway, atau database server.

## Menjalankan

Dari root proyek:

```bash
mvn clean test
mvn exec:java
```

Atau kompilasi langsung:

```bash
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out warungtujuhberadik.Main
```

Jalankan dari root proyek agar lokasi `data/warung.dat` konsisten. Folder `data/` dan file data dibuat otomatis saat pertama kali aplikasi dijalankan. File tersebut diabaikan Git.

## Akun demo

| Peran | Username | Password |
|---|---|---|
| Admin/Pemilik | `admin` | `admin123` |
| Kasir | `kasir` | `kasir123` |

Akun dan harga menu tersebut hanya data demo. Ganti atau hapus data demo sebelum pemakaian nyata.

## Fitur

- Login dengan password PBKDF2 dan pembatasan peran.
- Admin: dashboard, kelola menu, transaksi, riwayat, dan laporan harian/bulanan.
- Kasir: daftar menu tersedia, transaksi, dan riwayat transaksi mereka sendiri.
- Keranjang dengan penggabungan menu yang sama, validasi pembayaran tunai, dan konfirmasi QRIS/e-wallet.
- Penyimpanan transaksi, detail snapshot nama/harga, pembayaran, dan struk monospaced 40 karakter.
- Laporan hanya menghitung transaksi berstatus selesai serta menampilkan menu terlaris yang seri.
- Penyimpanan atomik melalui file sementara sebelum mengganti `data/warung.dat`.

## Batasan versi ini

Aplikasi tidak menyediakan pemesanan mandiri pelanggan, aplikasi web/mobile, integrasi payment gateway, pembatalan transaksi tersimpan, biaya/laba-rugi, atau database relasional. Fitur tersebut memerlukan perubahan kebutuhan terlebih dahulu.

## Struktur utama

```text
src/main/java/warungtujuhberadik/
├── Main.java
├── config/       Konfigurasi, DataAwal
├── model/        Model domain dan model laporan
├── repository/   DataRepository, FileDataRepository
├── service/      Auth, menu, transaksi, laporan, struk
├── ui/           Frame dan panel Swing
└── util/         Format Rupiah, generator ID, password
```

UI hanya memanggil service. Service memvalidasi aturan bisnis dan menggunakan repository untuk menyimpan data.
