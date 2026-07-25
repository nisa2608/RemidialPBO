package klinik.view;

import klinik.dao.DokterDao;
import klinik.exception.DataTidakDitemukanException;
import klinik.model.Dokter;
import klinik.util.Validator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Form Data Master Dokter: tambah, ubah, hapus, cari, tampilkan.
 */
public class DokterFrame extends JFrame {

    private final DokterDao dokterDao = new DokterDao();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Nama", "JK", "Telepon", "Spesialisasi", "Jadwal Praktik"}, 0);
    private final JTable table = new JTable(model);

    private JTextField txtId, txtNama, txtTelepon, txtSpesialisasi, txtJadwal;
    private JComboBox<String> cbJK;
    private JTextField txtCari;

    public DokterFrame() {
        setTitle("Data Master - Dokter");
        setSize(820, 480);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        add(buildFormPanel(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildSearchPanel(), BorderLayout.SOUTH);

        muatData(null);
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 4, 6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Form Dokter"));

        txtId = new JTextField();
        txtNama = new JTextField();
        cbJK = new JComboBox<>(new String[]{"Laki-laki", "Perempuan"});
        txtTelepon = new JTextField();
        txtSpesialisasi = new JTextField();
        txtJadwal = new JTextField();

        panel.add(new JLabel("ID Dokter:")); panel.add(txtId);
        panel.add(new JLabel("Nama:")); panel.add(txtNama);
        panel.add(new JLabel("Jenis Kelamin:")); panel.add(cbJK);
        panel.add(new JLabel("No. Telepon:")); panel.add(txtTelepon);
        panel.add(new JLabel("Spesialisasi:")); panel.add(txtSpesialisasi);
        panel.add(new JLabel("Jadwal Praktik:")); panel.add(txtJadwal);

        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersihkan = new JButton("Bersihkan");
        panel.add(btnTambah); panel.add(btnUbah); panel.add(btnHapus); panel.add(btnBersihkan);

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
        JButton btnSemua = new JButton("Tampilkan Semua");
        panel.add(new JLabel("Cari (nama/spesialisasi):"));
        panel.add(txtCari); panel.add(btnCari); panel.add(btnSemua);

        btnCari.addActionListener(e -> muatData(txtCari.getText()));
        btnSemua.addActionListener(e -> muatData(null));
        return panel;
    }

    private void muatData(String keyword) {
        try {
            model.setRowCount(0);
            List<Dokter> daftar = Validator.isKosong(keyword) ? dokterDao.tampilkanSemua() : dokterDao.cariByKeyword(keyword.trim());
            for (Dokter d : daftar) {
                model.addRow(new Object[]{d.getId(), d.getNama(), d.getJenisKelamin(), d.getNoTelepon(), d.getSpesialisasi(), d.getJadwalPraktik()});
            }
        } catch (SQLException ex) {
            tampilkanError("Gagal memuat data dokter", ex);
        }
    }

    private void tambahData() {
        try {
            dokterDao.tambah(ambilDariForm());
            JOptionPane.showMessageDialog(this, "Data dokter berhasil ditambahkan.");
            bersihkanForm();
            muatData(null);
        } catch (SQLException ex) {
            tampilkanError("Gagal menambah data dokter", ex);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input tidak valid", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void ubahData() {
        try {
            dokterDao.ubah(ambilDariForm());
            JOptionPane.showMessageDialog(this, "Data dokter berhasil diubah.");
            bersihkanForm();
            muatData(null);
        } catch (DataTidakDitemukanException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Data tidak ditemukan", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            tampilkanError("Gagal mengubah data dokter", ex);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input tidak valid", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void hapusData() {
        if (Validator.isKosong(txtId.getText())) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan dihapus terlebih dahulu.");
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus dokter " + txtId.getText() + "?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) return;
        try {
            dokterDao.hapus(txtId.getText().trim());
            JOptionPane.showMessageDialog(this, "Data dokter berhasil dihapus.");
            bersihkanForm();
            muatData(null);
        } catch (DataTidakDitemukanException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Data tidak ditemukan", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            tampilkanError("Gagal menghapus data dokter", ex);
        }
    }

    private Dokter ambilDariForm() {
        if (Validator.isKosong(txtId.getText()) || Validator.isKosong(txtNama.getText())) {
            throw new IllegalArgumentException("ID dan Nama wajib diisi.");
        }
        return new Dokter(
                txtId.getText().trim(),
                Validator.kapitalisasiAwal(txtNama.getText()),
                (String) cbJK.getSelectedItem(),
                txtTelepon.getText().trim(),
                txtSpesialisasi.getText().trim(),
                txtJadwal.getText().trim()
        );
    }

    private void isiFormDariTabel() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        txtId.setText(model.getValueAt(row, 0).toString());
        txtNama.setText(model.getValueAt(row, 1).toString());
        cbJK.setSelectedItem(model.getValueAt(row, 2).toString());
        txtTelepon.setText(model.getValueAt(row, 3).toString());
        txtSpesialisasi.setText(model.getValueAt(row, 4).toString());
        txtJadwal.setText(model.getValueAt(row, 5).toString());
    }

    private void bersihkanForm() {
        txtId.setText(""); txtNama.setText(""); txtTelepon.setText("");
        txtSpesialisasi.setText(""); txtJadwal.setText("");
        table.clearSelection();
    }

    private void tampilkanError(String pesan, Exception ex) {
        JOptionPane.showMessageDialog(this, pesan + ":\n" + ex.getMessage(), "Terjadi Kesalahan", JOptionPane.ERROR_MESSAGE);
    }
}
