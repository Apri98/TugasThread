import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class App extends JFrame {
    private final MahasiswaDAO dao = new MahasiswaDAO();

    private final JTextField txtNim = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JTextField txtJurusan = new JTextField();

    private final JButton btnTambah = new JButton("Tambah");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnBersih = new JButton("Bersihkan");

    private final JLabel lblStatus = new JLabel("Siap");

    private final DefaultTableModel model = new DefaultTableModel(
            new String[] { "NIM", "Nama", "Jurusan" }, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);

    private interface Aksi {
        void jalankan() throws Exception;
    }

    public App() {
        super("Data Mahasiswa");

        JPanel form = new JPanel(new GridLayout(3, 2, 5, 5));
        form.add(new JLabel("NIM"));
        form.add(txtNim);
        form.add(new JLabel("Nama"));
        form.add(txtNama);
        form.add(new JLabel("Jurusan"));
        form.add(txtJurusan);

        JPanel tombol = new JPanel();
        tombol.add(btnTambah);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnBersih);

        JPanel atas = new JPanel(new BorderLayout(5, 5));
        atas.add(form, BorderLayout.CENTER);
        atas.add(tombol, BorderLayout.SOUTH);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(lblStatus, BorderLayout.SOUTH);

        btnTambah.addActionListener(e -> {
            if (formKosong()) return;
            Mahasiswa m = dariForm();
            proses("Saving...", () -> dao.tambah(m), "Data tersimpan");
        });

        btnUbah.addActionListener(e -> {
            if (formKosong()) return;
            Mahasiswa m = dariForm();
            proses("Saving...", () -> dao.ubah(m), "Data diubah");
        });

        btnHapus.addActionListener(e -> {
            if (formKosong()) return;
            String nim = txtNim.getText().trim();
            int jawab = JOptionPane.showConfirmDialog(this,
                    "Hapus NIM " + nim + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (jawab == JOptionPane.YES_OPTION) {
                proses("Deleting...", () -> dao.hapus(nim), "Data dihapus");
            }
        });

        btnBersih.addActionListener(e -> bersihkan());

        tabel.getSelectionModel().addListSelectionListener(e -> {
            int baris = tabel.getSelectedRow();
            if (baris >= 0) {
                txtNim.setText(model.getValueAt(baris, 0).toString());
                txtNama.setText(model.getValueAt(baris, 1).toString());
                txtJurusan.setText(model.getValueAt(baris, 2).toString());
                txtNim.setEditable(false);
            }
        });

        setSize(600, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        proses("Memuat data...", () -> { }, "Siap");
    }

    // Pola: DB di thread lain > invokeLater > update GUI
    private void proses(String pesan, Aksi aksi, String pesanSukses) {
        aktifkanTombol(false);
        lblStatus.setText(pesan);

        new Thread(() -> {
            try {
                Thread.sleep(2000); // sengaja diperlambat agar "Saving..." terlihat
                aksi.jalankan();
                List<Mahasiswa> daftar = dao.ambilSemua();

                SwingUtilities.invokeLater(() -> {
                    model.setRowCount(0);
                    for (Mahasiswa m : daftar) {
                        model.addRow(new Object[] { m.nim(), m.nama(), m.jurusan() });
                    }
                    bersihkan();
                    lblStatus.setText(pesanSukses);
                    aktifkanTombol(true);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("Gagal");
                    aktifkanTombol(true);
                    JOptionPane.showMessageDialog(this, ex.getMessage());
                });
            }
        }).start();
    }

    private void aktifkanTombol(boolean aktif) {
        btnTambah.setEnabled(aktif);
        btnUbah.setEnabled(aktif);
        btnHapus.setEnabled(aktif);
        btnBersih.setEnabled(aktif);
    }

    private Mahasiswa dariForm() {
        return new Mahasiswa(txtNim.getText().trim(),
                txtNama.getText().trim(), txtJurusan.getText().trim());
    }

    private boolean formKosong() {
        if (txtNim.getText().isBlank() || txtNama.getText().isBlank()
                || txtJurusan.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Semua kolom harus diisi!");
            return true;
        }
        return false;
    }

    private void bersihkan() {
        tabel.clearSelection();
        txtNim.setText("");
        txtNama.setText("");
        txtJurusan.setText("");
        txtNim.setEditable(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new App().setVisible(true));
    }
}