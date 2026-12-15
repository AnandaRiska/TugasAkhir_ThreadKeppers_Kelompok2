package view;

import config.KoneksiDB;
import dao.PinjamanDAO;
import java.awt.*;
import java.sql.*;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.*;
import model.Pinjaman;

public class PinjamanForm extends JFrame {
    private final PinjamanDAO pinjamanDAO = new PinjamanDAO();
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"Anggota", "Non-Anggota"});
    private final JTextField txtNamaPeminjam = new JTextField(20);
    private final JTextField txtTanggalPinjam = new JTextField("2026-12-08", 12);
    private final JTextField txtJumlahPinjaman = new JTextField(12);
    private final JTextField txtLamaBulan = new JTextField("1", 6);

    private final JLabel lblBunga = new JLabel("3.0% / bulan");
    private final JLabel lblPotongan = new JLabel("Rp0");
    private final JLabel lblDanaDiterima = new JLabel("Rp0");

    private final JButton btnHitung = new JButton("Hitung Potongan");
    private final JButton btnSimpan = new JButton("Simpan Pinjaman");

    public PinjamanForm() {
        setTitle("Pinjaman Kas Arisan - Thread Keepers");
        setSize(480, 360);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        JPanel panel = new JPanel(new GridLayout(9, 2, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        panel.add(new JLabel("Status Peminjam:"));
        panel.add(cmbStatus);

        panel.add(new JLabel("Nama Peminjam:"));
        panel.add(txtNamaPeminjam);

        panel.add(new JLabel("Tanggal Pinjam (YYYY-MM-DD):"));
        panel.add(txtTanggalPinjam);

        panel.add(new JLabel("Jumlah Pinjaman (Rp):"));
        panel.add(txtJumlahPinjaman);

        panel.add(new JLabel("Lama Pinjam (Bulan):"));
        panel.add(txtLamaBulan);

        panel.add(new JLabel("Tarif Potongan:"));
        panel.add(lblBunga);

        panel.add(new JLabel("Total Potongan Bunga:"));
        panel.add(lblPotongan);

        panel.add(new JLabel("Dana Bersih Diterima:"));
        panel.add(lblDanaDiterima);

        panel.add(btnHitung);
        panel.add(btnSimpan);

        add(panel);

        cmbStatus.addActionListener(e -> hitungPreview());
        btnHitung.addActionListener(e -> hitungPreview());
        btnSimpan.addActionListener(e -> simpanPinjaman());
    }

    private Pinjaman buatObjekPinjaman() {
        String nama = txtNamaPeminjam.getText().trim();
        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama peminjam wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        double jumlah;
        int bulan;
        Date tgl;
        try {
            jumlah = Double.parseDouble(txtJumlahPinjaman.getText().trim());
            bulan = Integer.parseInt(txtLamaBulan.getText().trim());
            if (jumlah <= 0 || bulan <= 0) {
                JOptionPane.showMessageDialog(this, "Jumlah pinjaman dan lama bulan harus lebih dari 0.", "Validasi", JOptionPane.WARNING_MESSAGE);
                return null;
            }
            tgl = Date.valueOf(txtTanggalPinjam.getText().trim());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Periksa input angka (jumlah/bulan) dan tanggal (YYYY-MM-DD).", "Validasi", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        Pinjaman pj = new Pinjaman();
        pj.setNamaPeminjam(nama);
        pj.setStatusPeminjam(cmbStatus.getSelectedItem().toString());
        pj.setTanggalPinjam(tgl);
        pj.setJumlahPinjaman(jumlah);
        pj.setLamaBulan(bulan);
        pj.hitungPotongan();
        return pj;
    }

    private void hitungPreview() {
        String status = cmbStatus.getSelectedItem().toString();
        lblBunga.setText("Anggota".equals(status) ? "3.0% / bulan" : "5.0% / bulan");

        try {
            double jumlah = Double.parseDouble(txtJumlahPinjaman.getText().trim());
            int bulan = Integer.parseInt(txtLamaBulan.getText().trim());
            Pinjaman pj = new Pinjaman();
            pj.setStatusPeminjam(status);
            pj.setJumlahPinjaman(jumlah);
            pj.setLamaBulan(bulan);
            pj.hitungPotongan();

            lblPotongan.setText(rupiah.format(pj.getPotonganBunga()));
            lblDanaDiterima.setText(rupiah.format(pj.getDanaDiterima()));
        } catch (Exception ignored) {
            lblPotongan.setText("Rp0");
            lblDanaDiterima.setText("Rp0");
        }
    }

    private void simpanPinjaman() {
        Pinjaman pj = buatObjekPinjaman();
        if (pj == null) return;

        // Jika peminjam adalah Anggota, cocokkan id_anggota jika ada di tabel anggota
        if ("Anggota".equals(pj.getStatusPeminjam())) {
            try (Connection conn = KoneksiDB.getConnection();
                 PreparedStatement ps = conn.prepareStatement("SELECT id_anggota FROM anggota WHERE nama_anggota = ? LIMIT 1")) {
                ps.setString(1, pj.getNamaPeminjam());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) pj.setIdAnggota(rs.getInt("id_anggota"));
                }
            } catch (SQLException ignored) { }
        }

        try {
            pinjamanDAO.simpanPinjaman(pj);
            JOptionPane.showMessageDialog(
                this,
                "Pinjaman tersimpan!\nPotongan (" + pj.getPersenBunga() + "% x " + pj.getLamaBulan() + " bln): " + rupiah.format(pj.getPotonganBunga()) +
                "\nDana diterima: " + rupiah.format(pj.getDanaDiterima())
            );
            txtNamaPeminjam.setText("");
            txtJumlahPinjaman.setText("");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan pinjaman: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}