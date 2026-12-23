import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MahasiswaDAO {

    // READ
    public List<Mahasiswa> ambilSemua() throws SQLException {
        List<Mahasiswa> daftar = new ArrayList<>();
        String sql = "SELECT nim, nama, jurusan FROM mahasiswa ORDER BY nim";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new Mahasiswa(
                        rs.getString("nim"),
                        rs.getString("nama"),
                        rs.getString("jurusan")));
            }
        }
        return daftar;
    }

    // CREATE
    public void tambah(Mahasiswa m) throws SQLException {
        simpan("INSERT INTO mahasiswa (nama, jurusan, nim) VALUES (?, ?, ?)",
                "Tambah " + m.nim(), m.nama(), m.jurusan(), m.nim());
    }

    // UPDATE
    public void ubah(Mahasiswa m) throws SQLException {
        simpan("UPDATE mahasiswa SET nama = ?, jurusan = ? WHERE nim = ?",
                "Ubah " + m.nim(), m.nama(), m.jurusan(), m.nim());
    }

    // DELETE
    public void hapus(String nim) throws SQLException {
        simpan("DELETE FROM mahasiswa WHERE nim = ?", "Hapus " + nim, nim);
    }

    // TRANSACTION: data dan log harus berhasil dua-duanya
    private void simpan(String sql, String aksi, String... isi) throws SQLException {
        try (Connection conn = Koneksi.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement data = conn.prepareStatement(sql);
                 PreparedStatement log = conn.prepareStatement(
                         "INSERT INTO log_aktivitas (aksi) VALUES (?)")) {

                for (int i = 0; i < isi.length; i++) {
                    data.setString(i + 1, isi[i]);
                }
                if (data.executeUpdate() == 0) {
                    throw new SQLException("NIM tidak ditemukan");
                }

                log.setString(1, aksi);
                log.executeUpdate();

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }
}