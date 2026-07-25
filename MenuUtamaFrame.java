package klinik.view;

import javax.swing.*;
import java.awt.*;

/**
 * Layar Menu Utama - pusat navigasi ke seluruh form aplikasi.
 */
public class MenuUtamaFrame extends JFrame {

    public MenuUtamaFrame() {
        setTitle("Menu Utama - Sistem Klinik Sederhana");
        setSize(420, 380);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        JLabel judul = new JLabel("MENU UTAMA");
        judul.setFont(new Font("SansSerif", Font.BOLD, 18));
        judul.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnPasien = new JButton("Data Master - Pasien");
        JButton btnDokter = new JButton("Data Master - Dokter");
        JButton btnObat = new JButton("Data Master - Obat");
        JButton btnPendaftaran = new JButton("Transaksi - Pendaftaran Kunjungan");
        JButton btnLaporan = new JButton("Laporan Kunjungan");
        JButton btnLogout = new JButton("Logout");

        for (JButton b : new JButton[]{btnPasien, btnDokter, btnObat, btnPendaftaran, btnLaporan, btnLogout}) {
            b.setAlignmentX(Component.CENTER_ALIGNMENT);
            b.setMaximumSize(new Dimension(300, 35));
        }

        panel.add(judul);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(btnPasien);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        panel.add(btnDokter);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        panel.add(btnObat);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        panel.add(btnPendaftaran);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        panel.add(btnLaporan);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(btnLogout);

        add(panel);

        btnPasien.addActionListener(e -> new PasienFrame().setVisible(true));
        btnDokter.addActionListener(e -> new DokterFrame().setVisible(true));
        btnObat.addActionListener(e -> new ObatFrame().setVisible(true));
        btnPendaftaran.addActionListener(e -> new PendaftaranFrame().setVisible(true));
        btnLaporan.addActionListener(e -> new LaporanFrame().setVisible(true));
        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
    }
}
