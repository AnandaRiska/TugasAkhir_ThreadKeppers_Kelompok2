package view;

import config.KoneksiDB;
import config.SecurityUtil;
import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class LoginForm extends JFrame {
    private final JTextField txtUsername = new JTextField(18);
    private final JPasswordField txtPassword = new JPasswordField(18);
    private final JButton btnLogin = new JButton("Masuk");

    public LoginForm() {
        setTitle("Login - Thread Keepers (Iuran & Arisan)");
        setSize(400, 230);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitle = new JLabel("LOGIN SISTEM THREAD KEEPERS", SwingConstants.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(lblTitle, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        panel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        panel.add(txtUsername, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        panel.add(txtPassword, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(btnLogin, gbc);

        add(panel);

        btnLogin.addActionListener(e -> prosesLogin());
        txtPassword.addActionListener(e -> prosesLogin());
    }

    private void prosesLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Username dan password wajib diisi.",
                "Validasi Login",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String passwordHash = SecurityUtil.sha256(password);
        String sql = "SELECT username, nama_lengkap, role FROM users " +
                     "WHERE username = ? AND password_hash = ? LIMIT 1";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, passwordHash);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Session.currentUsername = rs.getString("username");
                    Session.currentNama = rs.getString("nama_lengkap");
                    Session.currentRole = rs.getString("role");

                    JOptionPane.showMessageDialog(
                        this,
                        "Login berhasil. Selamat datang, " + Session.currentNama + " (" + Session.currentRole + ").",
                        "Sukses",
                        JOptionPane.INFORMATION_MESSAGE
                    );

                    if ("Petugas".equalsIgnoreCase(Session.currentRole)) {
                        new PetugasMenuForm().setVisible(true);
                    } else {
                        new MainMenuForm().setVisible(true);
                    }
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(
                        this,
                        "Login gagal: username atau password salah.",
                        "Gagal Login",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal terhubung ke database: " + ex.getMessage(),
                "Error Koneksi",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}