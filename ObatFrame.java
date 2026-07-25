package klinik.view;

import klinik.dao.ObatDao;
import klinik.exception.DataTidakDitemukanException;
import klinik.model.Obat;
import klinik.util.Validator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ObatFrame extends JFrame {

    private final ObatDao obatDao = new ObatDao();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Kode", "Nama Obat", "Satuan", "Harga", "Stok"}, 0);
    private final JTable table = new JTable(model);

    private JTextField txtKode, txtNama, txtSatuan, txtHarga, txtStok, txtCari;

    public ObatFrame() {
        setTitle("Data Master - Obat");
        setSize(750, 460);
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
        panel.setBorder(BorderFactory.createTitledBorder("Form Obat"));

        txtKode = new JTextField();
        txtNama = new JTextField();
        txtSatuan = new JTextField();
        txtHarga = new JTextField();
        txtStok = new JTextField();

        panel.add(new JLabel("Kode Obat:")); panel.add(txtKode);
        panel.add(new JLabel("Nama Obat:")); panel.add(txtNama);
        panel.add(new JLabel("Satuan:")); panel.add(txtSatuan);
        panel.add(new JLabel("Harga Satuan:")); panel.add(txtHarga);
        panel.add(new JLabel("Stok:")); panel.add(txtStok);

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
        panel.add(new JLabel("Cari nama obat:"));
        panel.add(txtCari); panel.add(btnCari); panel.add(btnSemua);

        btnCari.addActionListener(e -> muatData(txtCari.getText()));
        btnSemua.addActionListener(e -> muatData(null));
        return panel;
    }

    private void muatData(String keyword) {
        try {
            model.setRowCount(0);
            List<Obat> daftar = Validator.isKosong(keyword) ? obatDao.tampilkanSemua() : obatDao.cariByKeyword(keyword.trim());
            for (Obat o : daftar) {
                model.addRow(new Object[]{o.getKodeObat(), o.getNamaObat(), o.getSatuan(), o.getHargaSatuan(), o.getStok()});
            }
        } catch (SQLException ex) {
            tampilkanError("Gagal memuat data obat", ex);
        }
    }

    private void tambahData() {
        try {
            obatDao.tambah(ambilDariForm());
            JOptionPane.showMessageDialog(this, "Data obat berhasil ditambahkan.");
            bersihkanForm();
            muatData(null);
        } catch (SQLException ex) {
            tampilkanError("Gagal menambah data obat", ex);
        } catch (IllegalArgumentException | NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input tidak valid", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void ubahData() {
        try {
            obatDao.ubah(ambilDariForm());
            JOptionPane.showMessageDialog(this, "Data obat berhasil diubah.");
            bersihkanForm();
            muatData(null);
        } catch (DataTidakDitemukanException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Data tidak ditemukan", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            tampilkanError("Gagal mengubah data obat", ex);
        } catch (IllegalArgumentException | NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input tidak valid", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void hapusData() {
        if (Validator.isKosong(txtKode.getText())) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan dihapus terlebih dahulu.");
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus obat " + txtKode.getText() + "?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) return;
        try {
            obatDao.hapus(txtKode.getText().trim());
            JOptionPane.showMessageDialog(this, "Data obat berhasil dihapus.");
            bersihkanForm();
            muatData(null);
        } catch (DataTidakDitemukanException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Data tidak ditemukan", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            tampilkanError("Gagal menghapus data obat", ex);
        }
    }

    private Obat ambilDariForm() {
        if (Validator.isKosong(txtKode.getText()) || Validator.isKosong(txtNama.getText())) {
            throw new IllegalArgumentException("Kode dan Nama obat wajib diisi.");
        }
        double harga;
        int stok;
        try {
            harga = Double.parseDouble(txtHarga.getText().trim());
            stok = Integer.parseInt(txtStok.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Harga dan stok harus berupa angka.");
        }
        return new Obat(txtKode.getText().trim(), Validator.kapitalisasiAwal(txtNama.getText()),
                txtSatuan.getText().trim(), harga, stok);
    }

    private void isiFormDariTabel() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        txtKode.setText(model.getValueAt(row, 0).toString());
        txtNama.setText(model.getValueAt(row, 1).toString());
        txtSatuan.setText(model.getValueAt(row, 2).toString());
        txtHarga.setText(model.getValueAt(row, 3).toString());
        txtStok.setText(model.getValueAt(row, 4).toString());
    }

    private void bersihkanForm() {
        txtKode.setText(""); txtNama.setText(""); txtSatuan.setText("");
        txtHarga.setText(""); txtStok.setText("");
        table.clearSelection();
    }

    private void tampilkanError(String pesan, Exception ex) {
        JOptionPane.showMessageDialog(this, pesan + ":\n" + ex.getMessage(), "Terjadi Kesalahan", JOptionPane.ERROR_MESSAGE);
    }
}
