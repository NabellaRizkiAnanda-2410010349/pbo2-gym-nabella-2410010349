-- Database Gym Fitness (MySQL / Laragon)
-- Aman dijalankan berulang: tidak menghapus data yang sudah ada.
-- Cara pakai di HeidiSQL: Berkas > Jalankan berkas SQL..., pilih file ini.

CREATE DATABASE IF NOT EXISTS `gymfitness_9` DEFAULT CHARACTER SET utf8mb4;
USE `gymfitness_9`;

CREATE TABLE IF NOT EXISTS `paket` (
  `id_paket` int NOT NULL AUTO_INCREMENT,
  `nama_paket` varchar(100) NOT NULL,
  `durasi_bulan` int NOT NULL,
  `harga` decimal(12,2) NOT NULL,
  PRIMARY KEY (`id_paket`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `member` (
  `id_member` int NOT NULL AUTO_INCREMENT,
  `nama` varchar(100) NOT NULL,
  `jenis_kelamin` enum('L','P') NOT NULL,
  `no_hp` varchar(20) DEFAULT NULL,
  `alamat` varchar(200) DEFAULT NULL,
  `tanggal_daftar` date NOT NULL,
  `id_paket` int DEFAULT NULL,
  PRIMARY KEY (`id_member`),
  KEY `id_paket` (`id_paket`),
  CONSTRAINT `member_ibfk_1` FOREIGN KEY (`id_paket`) REFERENCES `paket` (`id_paket`) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `pembayaran` (
  `id_pembayaran` int NOT NULL AUTO_INCREMENT,
  `id_member` int NOT NULL,
  `tanggal_bayar` date NOT NULL,
  `jumlah` decimal(12,2) NOT NULL,
  `metode` varchar(30) NOT NULL,
  `keterangan` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`id_pembayaran`),
  KEY `id_member` (`id_member`),
  CONSTRAINT `pembayaran_ibfk_1` FOREIGN KEY (`id_member`) REFERENCES `member` (`id_member`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `trainer` (
  `id_trainer` int NOT NULL AUTO_INCREMENT,
  `nama` varchar(100) NOT NULL,
  `spesialisasi` varchar(100) DEFAULT NULL,
  `no_hp` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id_trainer`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `users` (
  `id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL,
  `password` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Data awal (INSERT IGNORE: dilewati kalau id sudah ada)
INSERT IGNORE INTO `paket` (`id_paket`, `nama_paket`, `durasi_bulan`, `harga`) VALUES
  (1, 'Paket 1 Bulan', 1, 100000.00),
  (2, 'Paket 3 Bulan', 3, 270000.00),
  (3, 'Paket 6 Bulan', 6, 500000.00);

INSERT IGNORE INTO `member` (`id_member`, `nama`, `jenis_kelamin`, `no_hp`, `alamat`, `tanggal_daftar`, `id_paket`) VALUES
  (1, 'Bebel', 'P', '081300000001', 'Jl. Merdeka', '2026-10-01', 1),
  (2, 'Rizky', 'L', '081300000002', 'Jl. Mawar', '2026-10-02', 2);

INSERT IGNORE INTO `pembayaran` (`id_pembayaran`, `id_member`, `tanggal_bayar`, `jumlah`, `metode`, `keterangan`) VALUES
  (1, 1, '2026-10-01', 100000.00, 'Cash', 'Pembayaran paket 1 bulan'),
  (2, 2, '2026-10-02', 270000.00, 'Transfer', 'Pembayaran paket 3 bulan');

INSERT IGNORE INTO `trainer` (`id_trainer`, `nama`, `spesialisasi`, `no_hp`) VALUES
  (1, 'Nabella Rizki Ananda', 'Strength Training', '081234567890'),
  (2, 'Syarkani', 'Cardio dan Fitness', '081298765432');

-- Akun login aplikasi: username admin, password admin123
INSERT IGNORE INTO `users` (`username`, `password`) VALUES ('admin', 'admin123');
