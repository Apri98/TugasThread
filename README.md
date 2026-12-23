# Data Mahasiswa: Thread dan Database pada Java

Aplikasi CRUD data mahasiswa dengan Java Swing dan MySQL.

## Fitur
- CRUD: tambah, lihat, ubah, dan hapus data mahasiswa
- DAO dengan Connection, PreparedStatement, ResultSet
- Transaction (commit dan rollback): perubahan data dan log tersimpan bersamaan
- Operasi database berjalan di thread terpisah, GUI diperbarui lewat `SwingUtilities.invokeLater`
- Saat proses berjalan, tombol dinonaktifkan dan muncul status (misalnya "Saving...")

## Struktur File
| File | Fungsi |
|---|---|
| `src/App.java` | GUI dan thread |
| `src/MahasiswaDAO.java` | Operasi CRUD dan transaction |
| `src/Mahasiswa.java` | Model data |
| `src/Koneksi.java` | Koneksi ke database |
| `lib/` | MySQL Connector/J |

## Cara Menjalankan
1. Jalankan MySQL di XAMPP.
2. Jalankan SQL berikut di phpMyAdmin:

```sql
CREATE DATABASE kampus;
USE kampus;

CREATE TABLE mahasiswa (
    nim VARCHAR(20) PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    jurusan VARCHAR(100) NOT NULL
);

CREATE TABLE log_aktivitas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    aksi VARCHAR(150) NOT NULL,
    waktu TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

3. Buka project di VS Code, lalu jalankan `App.java`.

Catatan: proses sengaja diberi jeda dengan `Thread.sleep` agar status "Saving..." terlihat.

## Screenshot
### Tampilan awal
![Tampilan awal](screenshot/awal.png)

### Saving
![Saving](screenshot/saving.png)

### Ubah data
![Ubah](screenshot/ubah.png)

### Hapus data
![Hapus](screenshot/hapus.png)

### Log transaction di database
![Log](screenshot/log.png)