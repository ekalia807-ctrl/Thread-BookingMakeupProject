CREATE DATABASE IF NOT EXISTS db_ekadhanda_makeup;
USE db_ekadhanda_makeup;

CREATE TABLE IF NOT EXISTS bookings (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama_klien VARCHAR(100) NOT NULL,
    paket_makeup VARCHAR(100) NOT NULL,
    tanggal_acara VARCHAR(30) NOT NULL,
    harga INT NOT NULL
);