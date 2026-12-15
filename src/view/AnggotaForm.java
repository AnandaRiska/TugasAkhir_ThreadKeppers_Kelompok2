package view;

import config.KoneksiDB;
import java.awt.*;
import java.sql.*;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class AnggotaForm extends JFrame {
    private int selectedIdAnggota = 0;

    private final JTextField txtNama = new JTextField(20);
    private final JTextField txtNoHp = new JTextField(20);
    private final JComboBox<PaketItem> cmbPaket = new JComboBox<>();

    private final JButton btnBersihkan = new JButton("Bersihkan Form");
    private final JButton btnHapus = new JButton("Hapus Anggota");
    private final JButton btnSimpan = new JButton("Simpan Anggota");

    // Tabel bawah kiri: Paket Arisan
    private final DefaultTableModel modelPaketArisan = new DefaultTableModel(
        new String[]{"Nomor Keanggotaan", "Nama Anggota", "No. HP", "Paket Arisan", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblPaketArisan = new JTable(modelPaketArisan);

    // Tabel bawah kanan: Total Uang
    private final DefaultTableModel modelTotalUang = new DefaultTableModel(
        new String[]{"Paket Arisan", "Nominal/Orang", "Anggota", "Total Uang"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblTotalUang = new JTable(modelTotalUang);
    private final JLabel lblGrandTotal = new JLabel("Total Keseluruhan Uang: Rp0");

    public AnggotaForm() {
        setTitle("Data & Tambah Anggota - Thread Keepers");
        setSize(1040, 560);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
        loadPaket();
        loadPaketArisan();
        loadTotalUang();
    }

    private void initComponents() {
        setLayout(new BorderLayout(8, 8));

        // Bagian atas: Form Tambah Anggota Baru + Tombol
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Tambah Anggota Baru"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.35;
        formPanel.add(new JLabel("Nama Anggota:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        formPanel.add(txtNama, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.35;
        formPanel.add(new JLabel("No. HP:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        formPanel.add(txtNoHp, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.35;
        formPanel.add(new JLabel("Pilih Paket:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        formPanel.add(cmbPaket, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        buttonPanel.add(btnBersihkan);
        buttonPanel.add(btnHapus);
        buttonPanel.add(btnSimpan);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        formPanel.add(buttonPanel, gbc);

        add(formPanel, BorderLayout.NORTH);

        // Bagian bawah: 2 tabel berdampingan (Kiri: Paket Arisan, Kanan: Total Uang)
        JPanel bottomPanel = new JPanel(new GridLayout(1, 2, 10, 8));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));

        JPanel panelKiri = new JPanel(new BorderLayout());
        panelKiri.setBorder(BorderFactory.createTitledBorder("Paket Arisan"));
        panelKiri.add(new JScrollPane(tblPaketArisan), BorderLayout.CENTER);

        JPanel panelKanan = new JPanel(new BorderLayout(4, 6));
        panelKanan.setBorder(BorderFactory.createTitledBorder("Total Uang"));
        panelKanan.add(new JScrollPane(tblTotalUang), BorderLayout.CENTER);

        lblGrandTotal.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblGrandTotal.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        panelKanan.add(lblGrandTotal, BorderLayout.SOUTH);

        bottomPanel.add(panelKiri);
        bottomPanel.add(panelKanan);
        add(bottomPanel, BorderLayout.CENTER);

        // Event tombol & klik baris tabel
        btnSimpan.addActionListener(e -> simpanAnggota());
        btnHapus.addActionListener(e -> hapusAnggota());
        btnBersihkan.addActionListener(e -> bersihkanForm());

        tblPaketArisan.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblPaketArisan.getSelectedRow() != -1) {
                int row = tblPaketArisan.getSelectedRow();
                selectedIdAnggota = Integer.parseInt(modelPaketArisan.getValueAt(row, 0).toString());
                txtNama.setText(modelPaketArisan.getValueAt(row, 1).toString());
                txtNoHp.setText(modelPaketArisan.getValueAt(row, 2).toString());
                pilihComboPaket(modelPaketArisan.getValueAt(row, 3).toString());
            }
        });
    }

    private void pilihComboPaket(String namaPaket) {
        for (int i = 0; i < cmbPaket.getItemCount(); i++) {
            if (cmbPaket.getItemAt(i).nama.equalsIgnoreCase(namaPaket)) {
                cmbPaket.setSelectedIndex(i);
                break;
            }
        }
    }

    private void loadPaket() {
        cmbPaket.removeAllItems();
        String sql = "SELECT id_jenis, nama_paket, nominal_wajib, maks_anggota FROM jenis_arisan ORDER BY id_jenis";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                cmbPaket.addItem(new PaketItem(
                    rs.getInt("id_jenis"),
                    rs.getString("nama_paket"),
                    rs.getDouble("nominal_wajib"),
                    rs.getInt("maks_anggota")
                ));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat paket arisan: " + ex.getMessage());
        }
    }

    private void loadPaketArisan() {
        modelPaketArisan.setRowCount(0);
        String sql = "SELECT a.id_anggota, a.nama_anggota, a.no_hp, j.nama_paket, a.status_aktif " +
                     "FROM anggota a JOIN jenis_arisan j ON a.id_jenis = j.id_jenis " +
                     "ORDER BY a.id_anggota DESC";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                modelPaketArisan.addRow(new Object[]{
                    rs.getInt("id_anggota"),
                    rs.getString("nama_anggota"),
                    rs.getString("no_hp"),
                    rs.getString("nama_paket"),
                    rs.getString("status_aktif")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data paket arisan: " + ex.getMessage());
        }
    }

    private void loadTotalUang() {
        modelTotalUang.setRowCount(0);
        NumberFormat rupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        double grandTotal = 0;

        String sql = "SELECT j.nama_paket, j.nominal_wajib, " +
                     "COUNT(DISTINCT a.id_anggota) AS jumlah_anggota, " +
                     "COALESCE(SUM(p.nominal), 0) AS total_uang " +
                     "FROM jenis_arisan j " +
                     "LEFT JOIN anggota a ON j.id_jenis = a.id_jenis AND a.status_aktif = 'Aktif' " +
                     "LEFT JOIN pembayaran_iuran p ON a.id_anggota = p.id_anggota " +
                     "GROUP BY j.id_jenis, j.nama_paket, j.nominal_wajib " +
                     "ORDER BY j.id_jenis";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                double nominalWajib = rs.getDouble("nominal_wajib");
                int jmlAnggota = rs.getInt("jumlah_anggota");
                double totalUang = rs.getDouble("total_uang");
                grandTotal += totalUang;

                modelTotalUang.addRow(new Object[]{
                    rs.getString("nama_paket"),
                    rupiah.format(nominalWajib),
                    jmlAnggota + " orang",
                    rupiah.format(totalUang)
                });
            }
            lblGrandTotal.setText("Total Keseluruhan Uang: " + rupiah.format(grandTotal));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat tabel total uang: " + ex.getMessage());
        }
    }

    private void simpanAnggota() {
        String nama = txtNama.getText().trim();
        String noHp = txtNoHp.getText().trim();
        PaketItem paket = (PaketItem) cmbPaket.getSelectedItem();

        if (nama.isEmpty() || noHp.isEmpty() || paket == null) {
            JOptionPane.showMessageDialog(this, "Nama anggota, No. HP, dan paket wajib diisi.");
            return;
        }

        String cekDuplikatSql = "SELECT COUNT(*) FROM anggota " +
                                "WHERE LOWER(TRIM(nama_anggota)) = LOWER(TRIM(?)) " +
                                "OR TRIM(no_hp) = TRIM(?)";
        String cekKuotaSql = "SELECT COUNT(*) FROM anggota WHERE id_jenis = ? AND status_aktif = 'Aktif'";
        String insertSql = "INSERT INTO anggota (nama_anggota, no_hp, id_jenis, status_aktif) VALUES (?, ?, ?, 'Aktif')";

        try (Connection conn = KoneksiDB.getConnection()) {
            try (PreparedStatement psDup = conn.prepareStatement(cekDuplikatSql)) {
                psDup.setString(1, nama);
                psDup.setString(2, noHp);
                try (ResultSet rs = psDup.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        JOptionPane.showMessageDialog(
                            this,
                            "Data anggota sudah terdaftar (nama atau No. HP sama). Tidak boleh ada data ganda!",
                            "Data Duplikat",
                            JOptionPane.WARNING_MESSAGE
                        );
                        return;
                    }
                }
            }

            try (PreparedStatement psCek = conn.prepareStatement(cekKuotaSql)) {
                psCek.setInt(1, paket.id);
                try (ResultSet rs = psCek.executeQuery()) {
                    if (rs.next() && rs.getInt(1) >= paket.maksAnggota) {
                        JOptionPane.showMessageDialog(
                            this,
                            "Kuota paket " + paket.nama + " sudah penuh (maksimal " + paket.maksAnggota + " orang).",
                            "Kuota Penuh",
                            JOptionPane.WARNING_MESSAGE
                        );
                        return;
                    }
                }
            }

            try (PreparedStatement psIns = conn.prepareStatement(insertSql)) {
                psIns.setString(1, nama);
                psIns.setString(2, noHp);
                psIns.setInt(3, paket.id);
                psIns.executeUpdate();
            }

            JOptionPane.showMessageDialog(this, "Anggota baru berhasil disimpan.");
            bersihkanForm();
            loadPaketArisan();
            loadTotalUang();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan anggota: " + ex.getMessage());
        }
    }

    private void hapusAnggota() {
        if (selectedIdAnggota == 0) {
            JOptionPane.showMessageDialog(
                this,
                "Klik salah satu baris data pada tabel Paket Arisan terlebih dahulu.",
                "Pilih Data",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if ("Petugas".equalsIgnoreCase(Session.currentRole)) {
            JOptionPane.showMessageDialog(
                this,
                "Akses ditolak: hanya Admin yang dapat menghapus data.",
                "Hak Akses",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin menghapus anggota dengan Nomor Keanggotaan " + selectedIdAnggota +
            " (" + txtNama.getText() + ") beserta riwayat iuran/pinjamannya?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi != JOptionPane.YES_OPTION) return;

        String hapusIuranSql = "DELETE FROM pembayaran_iuran WHERE id_anggota = ?";
        String hapusPinjamanSql = "DELETE FROM pinjaman WHERE id_anggota = ?";
        String hapusAnggotaSql = "DELETE FROM anggota WHERE id_anggota = ?";

        try (Connection conn = KoneksiDB.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psIuran = conn.prepareStatement(hapusIuranSql)) {
                    psIuran.setInt(1, selectedIdAnggota);
                    psIuran.executeUpdate();
                }

                try (PreparedStatement psPinjam = conn.prepareStatement(hapusPinjamanSql)) {
                    psPinjam.setInt(1, selectedIdAnggota);
                    psPinjam.executeUpdate();
                }

                try (PreparedStatement psAnggota = conn.prepareStatement(hapusAnggotaSql)) {
                    psAnggota.setInt(1, selectedIdAnggota);
                    psAnggota.executeUpdate();
                }

                conn.commit();
                JOptionPane.showMessageDialog(this, "Data anggota berhasil dihapus.");
                bersihkanForm();
                loadPaketArisan();
                loadTotalUang();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal menghapus data anggota.\nDetail: " + ex.getMessage(),
                "Gagal Hapus",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void bersihkanForm() {
        selectedIdAnggota = 0;
        txtNama.setText("");
        txtNoHp.setText("");
        tblPaketArisan.clearSelection();
    }

    private static class PaketItem {
        final int id;
        final String nama;
        final double nominalWajib;
        final int maksAnggota;

        PaketItem(int id, String nama, double nominalWajib, int maksAnggota) {
            this.id = id;
            this.nama = nama;
            this.nominalWajib = nominalWajib;
            this.maksAnggota = maksAnggota;
        }

        @Override
        public String toString() {
            return nama + " (Maks " + maksAnggota + " orang)";
        }
    }
}