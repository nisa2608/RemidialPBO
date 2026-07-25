package klinik.view;

import klinik.dao.PasienDao;
import klinik.exception.DataTidakDitemukanException;
import klinik.model.Pasien;
import klinik.util.Validator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Form Data Master Pasien: tambah, ubah, hapus, cari, dan tampilkan data pasien.
 */
public class PasienFrame extends JFrame {

    private final PasienDao pasienDao = new PasienDao();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Nama", "JK", "Telepon", "Tgl Lahir", "Alamat", "Gol. Darah"}, 0);
    private final JTable table = new JTable(model);

    private JTextField txtId, txtNama, txtTelepon, txtAlamat, txtTglLahir;
    private JComboBox<String> cbJK, cbGolDarah;
    private JTextField txtCari;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public PasienFrame() {
        setTitle("Data Master - Pasien");
        setSize(820, 520);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(10, 10));

        add(buildFormPanel(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildSearchPanel(), BorderLayout.SOUTH);

        muatData(null);
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 6, 6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Form Pasien"));

        txtId = new JTextField();
        txtNama = new JTextField();
        cbJK = new JComboBox<>(new String[]{"Laki-laki", "Perempuan"});
        txtTelepon = new JTextField();
        txtTglLahir = new JTextField("yyyy-MM-dd");
        txtAlamat = new JTextField();
        cbGolDarah = new JComboBox<>(new String[]{"A", "B", "AB", "O"});

        panel.add(new JLabel("ID Pasien:"));
        panel.add(txtId);
        panel.add(new JLabel("Nama:"));
        panel.add(txtNama);
        panel.add(new JLabel("Jenis Kelamin:"));
        panel.add(cbJK);

        panel.add(new JLabel("No. Telepon:"));
        panel.add(txtTelepon);
        panel.add(new JLabel("Tgl Lahir:"));
        panel.add(txtTglLahir);
        panel.add(new JLabel("Gol. Darah:"));
        panel.add(cbGolDarah);

        panel.add(new JLabel("Alamat:"));
        panel.add(txtAlamat);

        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersihkan = new JButton("Bersihkan");

        panel.add(btnTambah);
        panel.add(btnUbah);
        panel.add(btnHapus);
        panel.add(btnBersihkan);

        btnTambah.addActionListener(e -> tambahData());
        btnUbah.addActionListener(e -> ubahData());
        btnHapus.addActionListener(e -> hapusData());
        btnBersihkan.addActionListener(e -> bersihkanForm());

        table.getSelectionModel().addListSelectionListener(e -> isiFormDariTabel());

        return panel;
    }

    private JPanel buildSearchPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtCari = new JTextField(20);
        JButton btnCari = new JButton("Cari");
        JButton btnTampilkanSemua = new JButton("Tampilkan Semua");
        panel.add(new JLabel("Cari (nama/ID):"));
        panel.add(txtCari);
        panel.add(btnCari);
        panel.add(btnTampilkanSemua);

        btnCari.addActionListener(e -> muatData(txtCari.getText()));
        btnTampilkanSemua.addActionListener(e -> muatData(null));

        return panel;
    }

    private void muatData(String keyword) {
        try {
            model.setRowCount(0);
            List<Pasien> daftar = Validator.isKosong(keyword)
                    ? pasienDao.tampilkanSemua()
                    : pasienDao.cariByKeyword(keyword.trim());
            for (Pasien p : daftar) {
                model.addRow(new Object[]{
                        p.getId(), p.getNama(), p.getJenisKelamin(), p.getNoTelepon(),
                        p.getTanggalLahir(), p.getAlamat(), p.getGolonganDarah()
                });
            }
        } catch (SQLException ex) {
            tampilkanError("Gagal memuat data pasien", ex);
        }
    }

    private void tambahData() {
        try {
            Pasien p = ambilDariForm();
            pasienDao.tambah(p);
            JOptionPane.showMessageDialog(this, "Data pasien berhasil ditambahkan.");
            bersihkanForm();
            muatData(null);
        } catch (SQLException ex) {
            tampilkanError("Gagal menambah data pasien", ex);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input tidak valid", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void ubahData() {
        try {
            Pasien p = ambilDariForm();
            pasienDao.ubah(p);
            JOptionPane.showMessageDialog(this, "Data pasien berhasil diubah.");
            bersihkanForm();
            muatData(null);
        } catch (DataTidakDitemukanException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Data tidak ditemukan", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            tampilkanError("Gagal mengubah data pasien", ex);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input tidak valid", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void hapusData() {
        if (Validator.isKosong(txtId.getText())) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan dihapus terlebih dahulu.");
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus pasien " + txtId.getText() + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) return;

        try {
            pasienDao.hapus(txtId.getText().trim());
            JOptionPane.showMessageDialog(this, "Data pasien berhasil dihapus.");
            bersihkanForm();
            muatData(null);
        } catch (DataTidakDitemukanException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Data tidak ditemukan", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            tampilkanError("Gagal menghapus data pasien", ex);
        }
    }

    private Pasien ambilDariForm() {
        if (Validator.isKosong(txtId.getText()) || Validator.isKosong(txtNama.getText())) {
            throw new IllegalArgumentException("ID dan Nama wajib diisi.");
        }
        if (!Validator.isKosong(txtTelepon.getText()) && !Validator.isNomorTelepon(txtTelepon.getText())) {
            throw new IllegalArgumentException("Format nomor telepon tidak valid (harus diawali 0, 10-14 digit).");
        }
        LocalDate tgl;
        try {
            tgl = LocalDate.parse(txtTglLahir.getText().trim(), FMT);
        } catch (Exception e) {
            throw new IllegalArgumentException("Format tanggal lahir harus yyyy-MM-dd, contoh: 2000-05-17");
        }
        return new Pasien(
                txtId.getText().trim(),
                Validator.kapitalisasiAwal(txtNama.getText()),
                (String) cbJK.getSelectedItem(),
                txtTelepon.getText().trim(),
                tgl,
                txtAlamat.getText().trim(),
                (String) cbGolDarah.getSelectedItem()
        );
    }

    private void isiFormDariTabel() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        txtId.setText(model.getValueAt(row, 0).toString());
        txtNama.setText(model.getValueAt(row, 1).toString());
        cbJK.setSelectedItem(model.getValueAt(row, 2).toString());
        txtTelepon.setText(model.getValueAt(row, 3).toString());
        txtTglLahir.setText(model.getValueAt(row, 4).toString());
        txtAlamat.setText(model.getValueAt(row, 5).toString());
        cbGolDarah.setSelectedItem(model.getValueAt(row, 6).toString());
    }

    private void bersihkanForm() {
        txtId.setText("");
        txtNama.setText("");
        txtTelepon.setText("");
        txtTglLahir.setText("yyyy-MM-dd");
        txtAlamat.setText("");
        table.clearSelection();
    }

    private void tampilkanError(String pesan, Exception ex) {
        JOptionPane.showMessageDialog(this, pesan + ":\n" + ex.getMessage(), "Terjadi Kesalahan", JOptionPane.ERROR_MESSAGE);
    }
}
