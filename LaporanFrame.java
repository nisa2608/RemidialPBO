package klinik.view;

import klinik.dao.PendaftaranDao;
import klinik.model.Pendaftaran;
import klinik.util.LogFile;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;

/**
 * Layar Laporan Kunjungan sederhana.
 * Menampilkan rekap seluruh kunjungan dan dapat diekspor ke file teks (FILE HANDLING).
 */
public class LaporanFrame extends JFrame {

    private final PendaftaranDao pendaftaranDao = new PendaftaranDao();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID Pendaftaran", "Pasien", "Dokter", "Waktu Daftar", "Keluhan", "Status"}, 0);
    private final JTable table = new JTable(model);
    private JLabel lblTotal;

    public LaporanFrame() {
        setTitle("Laporan Kunjungan");
        setSize(850, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnMuat = new JButton("Muat Laporan");
        JButton btnEkspor = new JButton("Ekspor ke File (.txt)");
        lblTotal = new JLabel("Total kunjungan: 0");
        top.add(btnMuat);
        top.add(btnEkspor);
        top.add(lblTotal);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnMuat.addActionListener(e -> muatLaporan());
        btnEkspor.addActionListener(e -> eksporLaporan());

        muatLaporan();
    }

    private void muatLaporan() {
        try {
            model.setRowCount(0);
            List<Pendaftaran> daftar = pendaftaranDao.tampilkanSemua();
            for (Pendaftaran p : daftar) {
                model.addRow(new Object[]{
                        p.getIdPendaftaran(), p.getPasien().getNama(), p.getDokter().getNama(),
                        p.getWaktuDaftar(), p.getKeluhan(), p.getStatus()
                });
            }
            lblTotal.setText("Total kunjungan: " + daftar.size());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat laporan:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eksporLaporan() {
        String namaFile = "laporan_kunjungan.txt";
        try (FileWriter fw = new FileWriter(namaFile);
             PrintWriter pw = new PrintWriter(fw)) {
            pw.println("LAPORAN KUNJUNGAN KLINIK");
            pw.println("=========================");
            for (int i = 0; i < model.getRowCount(); i++) {
                pw.printf("%s | %s -> %s | %s | %s | %s%n",
                        model.getValueAt(i, 0), model.getValueAt(i, 1), model.getValueAt(i, 2),
                        model.getValueAt(i, 3), model.getValueAt(i, 4), model.getValueAt(i, 5));
            }
            pw.println("=========================");
            pw.println("Total kunjungan: " + model.getRowCount());

            LogFile.tulisLog("Ekspor laporan kunjungan ke " + namaFile);
            JOptionPane.showMessageDialog(this, "Laporan berhasil diekspor ke file: " + namaFile);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengekspor laporan:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
