package klinik.view;

import klinik.util.LogFile;
import klinik.util.Validator;

import javax.swing.*;
import java.awt.*;

/**
 * Layar Login sederhana (autentikasi statis untuk keperluan tugas).
 */
public class LoginFrame extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;

    public LoginFrame() {
        setTitle("Login - Sistem Klinik Sederhana");
        setSize(380, 260);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel judul = new JLabel("SISTEM KLINIK SEDERHANA", SwingConstants.CENTER);
        judul.setFont(new Font("SansSerif", Font.BOLD, 16));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(judul, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1; gbc.gridx = 0;
        panel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        txtUsername = new JTextField(15);
        panel.add(txtUsername, gbc);

        gbc.gridy = 2; gbc.gridx = 0;
        panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        txtPassword = new JPasswordField(15);
        panel.add(txtPassword, gbc);

        JButton btnLogin = new JButton("Login");
        gbc.gridy = 3; gbc.gridx = 0; gbc.gridwidth = 2;
        panel.add(btnLogin, gbc);

        add(panel);

        btnLogin.addActionListener(e -> prosesLogin());
        txtPassword.addActionListener(e -> prosesLogin());
    }

    private void prosesLogin() {
        String user = txtUsername.getText();
        String pass = new String(txtPassword.getPassword());

        if (Validator.isKosong(user) || Validator.isKosong(pass)) {
            JOptionPane.showMessageDialog(this, "Username dan password wajib diisi.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Autentikasi statis sederhana - dapat dikembangkan ke tabel user di database
        if (user.equals("admin") && pass.equals("admin123")) {
            LogFile.tulisLog("Login berhasil: " + user);
            JOptionPane.showMessageDialog(this, "Login berhasil. Selamat datang, " + user + "!");
            new MenuUtamaFrame().setVisible(true);
            dispose();
        } else {
            LogFile.tulisLog("Login GAGAL untuk username: " + user);
            JOptionPane.showMessageDialog(this, "Username atau password salah.", "Gagal Login", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
