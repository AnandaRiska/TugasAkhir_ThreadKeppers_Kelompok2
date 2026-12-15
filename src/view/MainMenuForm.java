package view;

import java.awt.*;
import javax.swing.*;

public class MainMenuForm extends JFrame {

    public MainMenuForm() {
        setTitle("Menu Utama - Thread Keepers");
        setSize(440, 320);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        JPanel panel = new JPanel(new GridLayout(6, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel lblInfo = new JLabel("Pengguna: " + Session.currentNama + " | Peran: " + Session.currentRole, SwingConstants.CENTER);
        lblInfo.setFont(new Font("SansSerif", Font.BOLD, 12));

        JButton btnAnggota = new JButton("1. Kelola & Tambah Anggota Baru");
        JButton btnIuran = new JButton("2. Pencatatan Iuran & Arisan (CRUD & Search)");
        JButton btnPinjaman = new JButton("3. Pinjaman Kas (Potongan 3% Anggota / 5% Non-Anggota)");
        JButton btnLaporan = new JButton("4. Laporan Iuran & Cetak/PDF");
        JButton btnLogout = new JButton("Logout");

        panel.add(lblInfo);
        panel.add(btnAnggota);
        panel.add(btnIuran);
        panel.add(btnPinjaman);
        panel.add(btnLaporan);
        panel.add(btnLogout);

        add(panel);

        btnAnggota.addActionListener(e -> new AnggotaForm().setVisible(true));
        btnIuran.addActionListener(e -> new IuranForm().setVisible(true));
        btnPinjaman.addActionListener(e -> new PinjamanForm().setVisible(true));
        btnLaporan.addActionListener(e -> new LaporanForm().setVisible(true));
        btnLogout.addActionListener(e -> {
            Session.currentUsername = "";
            Session.currentNama = "";
            Session.currentRole = "";
            new LoginForm().setVisible(true);
            dispose();
        });
    }
}