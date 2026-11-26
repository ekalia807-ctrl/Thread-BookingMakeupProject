# Booking Makeup Manager (Java Thread & JDBC)

Aplikasi desktop sederhana pakai Java Swing buat nyatet booking makeup (ekadhanda makeup) yang sudah tersambung ke database MySQL. 

## Identitas
- **Nama:** Ni Wayan Eka Aprilianti
- **NIM:** F1D02410021
- **Mata Kuliah:** Pemrograman Berorientasi Objek 

## Isi Folder Project
- `lib/mysql-connector-j-26.10.0.jar` — library penghubung Java ke MySQL
- `src/DatabaseConfig.java` — pengaturan koneksi ke database `db_ekadhanda_makeup`
- `src/Booking.java` — class model buat menampung data booking
- `src/BookingDAO.java` — class DAO buat ngurus query database (insert & select)
- `src/BookingMakeupApp.java` — tampilan utama GUI Swing sekaligus pengaturan thread
- `booking_makeup.sql` — script SQL buat bikin database dan tabel `bookings`
- `screenshot.png` — tampilan aplikasi saat dijalankan

## Penjelasan Singkat Program
1. **Koneksi Database & DAO (`BookingDAO.java`)**
   - Pakai `Connection` dan `PreparedStatement` buat ngirim query SQL dengan aman.
   - Waktu simpan data baru (`insertBooking`), transaksi diatur manual pakai `setAutoCommit(false)`, `commit()` kalau berhasil, dan `rollback()` kalau terjadi error.
   - Waktu nampilin data (`getAllBookings`), hasilnya dibaca pakai `ResultSet` lalu dimasukin ke list buat ditampilin di tabel.
2. **Thread & GUI (`BookingMakeupApp.java`)**
   - saat tombol **Save Booking** diklik, tombol langsung di disable (`setEnabled(false)`) dan label status berubah jadi `"Saving…"` agar tidak kepencet dua kali.
   - Proses simpan dan ambil data dari database dijalankan di background thread pakai `ExecutorService` supaya tampilan aplikasinya tetap lancar dan nggak macet.
   - Setelah urusan database selesai, update isi tabel dan pengaktifan tombol dikembalikan ke Event Dispatch Thread (EDT) lewat `SwingUtilities.invokeLater(...)`.

## Cara Menjalankan
1. Nyalakan MySQL di Laragon, lalu jalankan isi file `booking_makeup.sql` buat bikin database `db_ekadhanda_makeup` dan tabel `bookings`.
2. Pastikan file `mysql-connector-j-26.10.0.jar` di folder `lib` sudah ditambahkan ke **Referenced Libraries** di VS Code.
3. Run file `BookingMakeupApp.java`.

## Screenshot Aplikasi
![Screenshot Aplikasi Booking Makeup](ss1.png)
![Screenshot Aplikasi Booking Makeup](ss2.png)
![Screenshot isi database di mysql](db-sql.png)