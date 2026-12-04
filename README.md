# Sistem Informasi Gym Fitness

Aplikasi desktop berbasis **Java Swing (NetBeans)** untuk mengelola data tempat fitness, terhubung ke database **MySQL (Laragon)** lewat JDBC. Dibuat sebagai tugas kuliah Pemrograman Berorientasi Objek.

## Fitur
- **Login** dengan validasi ke tabel `users`
- **Beranda**: ringkasan jumlah member, paket, trainer, dan total pembayaran
- **Member**: tambah, ubah, hapus, dan cari berdasarkan nama
- **Paket**: kelola nama paket, durasi (bulan), dan harga
- **Trainer**: kelola nama, spesialisasi, dan nomor HP
- **Pembayaran**: catat pembayaran member (jumlah terisi otomatis sesuai harga paket)
- Validasi input dan konfirmasi sebelum menghapus data

## Teknologi
Java (Swing), NetBeans, MySQL (Laragon), JDBC (MySQL Connector/J), HeidiSQL

## Struktur Database (`gymfitness_9`)
| Tabel | Kolom |
|---|---|
| `member` | id_member, nama, jenis_kelamin, no_hp, alamat, tanggal_daftar, id_paket |
| `paket` | id_paket, nama_paket, durasi_bulan, harga |
| `pembayaran` | id_pembayaran, id_member, tanggal_bayar, jumlah, metode, keterangan |
| `trainer` | id_trainer, nama, spesialisasi, no_hp |
| `users` | id, username, password |

## Cara Menjalankan
1. Buka **Laragon**, klik **Start All** (pastikan MySQL berjalan).
2. Buka **HeidiSQL**, lalu impor file `gymfitness_9.sql` (menu *Berkas > Muat berkas SQL*, tekan F9).
3. Buka proyek di NetBeans (*File > Open Project*).
4. Tambahkan driver MySQL: klik kanan **Libraries > Add JAR/Folder**, pilih `mysql-connector-j`.
5. Klik kanan proyek > **Clean and Build**, lalu tekan **F6** untuk menjalankan.
6. Login dengan:
   - Username: `admin`
   - Password: `admin123`

## Pengaturan Koneksi
Pengaturan database ada di `Koneksi.java` (default: host `localhost`, port `3306`, user `root`, password kosong, database `gymfitness_9`).
