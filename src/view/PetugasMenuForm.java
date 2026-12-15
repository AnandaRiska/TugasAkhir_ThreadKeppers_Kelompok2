package view;

import java.awt.*;
import javax.swing.*;

public class PetugasMenuForm extends JFrame {

    public PetugasMenuForm() {
        setTitle("Menu Petugas - Thread Keepers");
        setSize(440, 300);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        JPanel panel = new JPanel(new GridLayout(5, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel lblInfo = new JLabel(
            "Petugas: " + Session.currentNama + " | Hak Akses: Input, Ubah & Laporan",
            SwingConstants.CENTER
        );
        lblInfo.setFont(new Font("SansSerif", Font.BOLD, 12));

        JButton btnAnggota = new JButton("1. Data & Tambah Anggota");
        JButton btnIuran = new JButton("2. Pencatatan Iuran Petugas (Tanpa Hapus)");
        JButton btnPinjaman = new JButton("3. Pinjaman Kas");
        JButton btnLogout = new JButton("Logout");

        panel.add(lblInfo);
        panel.add(btnAnggota);
        panel.add(btnIuran);
        panel.add(btnPinjaman);
        panel.add(btnLogout);

        add(panel);

        btnAnggota.addActionListener(e -> new AnggotaForm().setVisible(true));
        btnIuran.addActionListener(e -> new PetugasIuranForm().setVisible(true));
        btnPinjaman.addActionListener(e -> new PinjamanForm().setVisible(true));
        btnLogout.addActionListener(e -> {
            Session.currentUsername = "";
            Session.currentNama = "";
            Session.currentRole = "";
            new LoginForm().setVisible(true);
            dispose();
        });
    }
}