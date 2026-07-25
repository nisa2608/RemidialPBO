package klinik.view;

import klinik.dao.DokterDao;
import klinik.dao.PasienDao;
import klinik.dao.PendaftaranDao;
import klinik.exception.DataTidakDitemukanException;
import klinik.model.Dokter;
import klinik.model.Pasien;
import klinik.model.Pendaftaran;
import klinik.util.Validator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Form Transaksi Pendaftaran: mencatat kunjungan pasien ke dokter tertentu.
 */
public class PendaftaranFrame extends JFrame {

    private final PendaftaranDao pendaftaranDao = new PendaftaranDao();
    private final PasienDao pasienDao = new PasienDao();
    private final DokterDao dokterDao = new DokterDao();

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID Pendaftaran", "Pasien", "Dokter", "Waktu Daftar", "Keluhan", "Status"}, 0);
    private final JTable table = new JTable(model);

    private JTextField txtId, txtKeluhan, txtCari;
    private JComboBox<Pasien> cbPasien;
    private JComboBox<Dokter> cbDokter;
    private JComboBox<String> cbStatus;

    public PendaftaranFrame() {
        setTitle("Transaksi - Pendaftaran Kunjungan");
        setSize(950, 520);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        add(buildFormPanel(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildSearchPanel(), BorderLayout.SOUTH);

        muatComboBox();
        muatData(null);
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 4, 6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Form Pendaftaran Kunjungan"));

        txtId = new JTextField();
        cbPasien = new JComboBox<>();
        cbDokter = new JComboBox<>();
        txtKeluhan = new JTextField();
        cbStatus = new JComboBox<>(new String[]{"Menunggu", "Diperiksa", "Selesai"});

        panel.add(new JLabel("ID Pendaftaran:")); panel.add(txtId);
        panel.add(new JLabel("Pilih Pasien:")); panel.add(cbPasien);
        panel.add(new JLabel("Pilih Dokter:")); panel.add(cbDokter);
        panel.add(new JLabel("Keluhan:")); panel.add(txtKeluhan);
        panel.add(new JLabel("Status:")); panel.add(cbStatus);

        JButton btnDaftar = new JButton("Daftarkan");
        JButton btnUbah = new JButton("Ubah Status");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersihkan = new JButton("Bersihkan");
        panel.add(btnDaftar); panel.add(btnUbah); panel.add(btnHapus); panel.add(btnBersihkan);

        btnDaftar.addActionListener(e -> tambahData());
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
        panel.add(new JLabel("Cari (nama pasien/dokter/status):"));
        panel.add(txtCari); panel.add(btnCari); panel.add(btnSemua);

        btnCari.addActionListener(e -> muatData(txtCari.getText()));
        btnSemua.addActionListener(e -> muatData(null));
        return panel;
    }

    private void muatComboBox() {
        try {
            cbPasien.removeAllItems();
            for (Pasien p : pasienDao.tampilkanSemua()) cbPasien.addItem(p);

            cbDokter.removeAllItems();
            for (Dokter d : dokterDao.tampilkanSemua()) cbDokter.addItem(d);
        } catch (SQLException ex) {
            tampilkanError("Gagal memuat daftar pasien/dokter", ex);
        }
    }

    private void muatData(String keyword) {
        try {
            model.setRowCount(0);
            List<Pendaftaran> daftar = Validator.isKosong(keyword)
                    ? pendaftaranDao.tampilkanSemua()
                    : pendaftaranDao.cariByKeyword(keyword.trim());
            for (Pendaftaran p : daftar) {
                model.addRow(new Object[]{
                        p.getIdPendaftaran(), p.getPasien().getNama(), p.getDokter().getNama(),
                        p.getWaktuDaftar(), p.getKeluhan(), p.getStatus()
                });
            }
        } catch (SQLException ex) {
            tampilkanError("Gagal memuat data pendaftaran", ex);
        }
    }

    private void tambahData() {
        try {
            if (Validator.isKosong(txtId.getText())) {
                throw new IllegalArgumentException("ID Pendaftaran wajib diisi.");
            }
            if (cbPasien.getSelectedItem() == null || cbDokter.getSelectedItem() == null) {
                throw new IllegalArgumentException("Data pasien/dokter belum tersedia. Tambahkan dulu di Data Master.");
            }
            Pendaftaran p = new Pendaftaran(
                    txtId.getText().trim(),
                    (Pasien) cbPasien.getSelectedItem(),
                    (Dokter) cbDokter.getSelectedItem(),
                    LocalDateTime.now(),
                    txtKeluhan.getText().trim(),
                    (String) cbStatus.getSelectedItem()
            );
            pendaftaranDao.tambah(p);
            JOptionPane.showMessageDialog(this, "Pendaftaran kunjungan berhasil disimpan.");
            bersihkanForm();
            muatData(null);
        } catch (SQLException ex) {
            tampilkanError("Gagal menyimpan pendaftaran", ex);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input tidak valid", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void ubahData() {
        try {
            if (Validator.isKosong(txtId.getText())) {
                throw new IllegalArgumentException("Pilih data pendaftaran yang akan diubah.");
            }
            Pendaftaran existing = pendaftaranDao.cariById(txtId.getText().trim());
            existing.setPasien((Pasien) cbPasien.getSelectedItem());
            existing.setDokter((Dokter) cbDokter.getSelectedItem());
            existing.setKeluhan(txtKeluhan.getText().trim());
            existing.setStatus((String) cbStatus.getSelectedItem());
            pendaftaranDao.ubah(existing);
            JOptionPane.showMessageDialog(this, "Data pendaftaran berhasil diubah.");
            bersihkanForm();
            muatData(null);
        } catch (DataTidakDitemukanException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Data tidak ditemukan", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            tampilkanError("Gagal mengubah data pendaftaran", ex);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input tidak valid", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void hapusData() {
        if (Validator.isKosong(txtId.getText())) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan dihapus terlebih dahulu.");
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus pendaftaran " + txtId.getText() + "?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) return;
        try {
            pendaftaranDao.hapus(txtId.getText().trim());
            JOptionPane.showMessageDialog(this, "Data pendaftaran berhasil dihapus.");
            bersihkanForm();
            muatData(null);
        } catch (DataTidakDitemukanException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Data tidak ditemukan", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            tampilkanError("Gagal menghapus data pendaftaran", ex);
        }
    }

    private void isiFormDariTabel() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        txtId.setText(model.getValueAt(row, 0).toString());
        txtKeluhan.setText(model.getValueAt(row, 4).toString());
        cbStatus.setSelectedItem(model.getValueAt(row, 5).toString());
        // Catatan: pemilihan ulang combo pasien/dokter yang tepat memerlukan
        // pencocokan objek; untuk kesederhanaan form, silakan pilih ulang manual jika perlu.
    }

    private void bersihkanForm() {
        txtId.setText("");
        txtKeluhan.setText("");
        table.clearSelection();
    }

    private void tampilkanError(String pesan, Exception ex) {
        JOptionPane.showMessageDialog(this, pesan + ":\n" + ex.getMessage(), "Terjadi Kesalahan", JOptionPane.ERROR_MESSAGE);
    }
}
