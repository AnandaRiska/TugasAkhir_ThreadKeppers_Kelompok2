package view;

import config.KoneksiDB;
import controller.IuranController;
import java.awt.*;
import java.sql.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.PembayaranIuran;

public class IuranForm extends JFrame {
    private final IuranController controller = new IuranController();
    private int selectedIdPembayaran = 0;

    private final JComboBox<AnggotaItem> cmbAnggota = new JComboBox<>();
    private final JComboBox<String> cmbBulan = new JComboBox<>(new String[]{
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    });
    private final JTextField txtTahun = new JTextField("2026", 8);
    private final JTextField txtTanggalBayar = new JTextField("2026-12-08", 12);
    private final JTextField txtNominal = new JTextField(10);
    private final JTextField txtKeterangan = new JTextField(18);

    private final JButton btnTambah = new JButton("Tambah");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");

    private final JTextField txtCari = new JTextField(16);
    private final JButton btnCari = new JButton("Cari");
    private final JButton btnTampilSemua = new JButton("Tampilkan Semua");

    private final DefaultTableModel tableModel = new DefaultTableModel(
        new String[]{"ID", "Nama Anggota", "Paket", "Bulan", "Tahun", "Tanggal Bayar", "Nominal", "Keterangan"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblIuran = new JTable(tableModel);

    public IuranForm() {
        setTitle("Pencatatan Iuran Anggota - Thread Keepers");
        setSize(960, 560);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
        loadAnggota();
        tampilkanData("");
    }

    private void initComponents() {
        setLayout(new BorderLayout(8, 8));

        JPanel formPanel = new JPanel(new GridLayout(3, 4, 8, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Pembayaran Iuran"));

        formPanel.add(new JLabel("Anggota:"));
        formPanel.add(cmbAnggota);
        formPanel.add(new JLabel("Bulan Iuran:"));
        formPanel.add(cmbBulan);

        formPanel.add(new JLabel("Tahun Iuran:"));
        formPanel.add(txtTahun);
        formPanel.add(new JLabel("Tanggal Bayar (YYYY-MM-DD):"));
        formPanel.add(txtTanggalBayar);

        formPanel.add(new JLabel("Nominal (Rp):"));
        formPanel.add(txtNominal);
        formPanel.add(new JLabel("Keterangan:"));
        formPanel.add(txtKeterangan);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(formPanel, BorderLayout.CENTER);

        // Baris tombol aksi tanpa tombol "Bersihkan"
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        actionPanel.add(btnTambah);
        actionPanel.add(btnUbah);
        actionPanel.add(btnHapus);
        actionPanel.add(new JSeparator(SwingConstants.VERTICAL));
        actionPanel.add(new JLabel("Cari Nama:"));
        actionPanel.add(txtCari);
        actionPanel.add(btnCari);
        actionPanel.add(btnTampilSemua);

        topPanel.add(actionPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(tblIuran), BorderLayout.CENTER);

        cmbAnggota.addActionListener(e -> isiNominalDefaultPaket());
        btnTambah.addActionListener(e -> simpan(false));
        btnUbah.addActionListener(e -> simpan(true));
        btnHapus.addActionListener(e -> hapusData());
        btnCari.addActionListener(e -> tampilkanData(txtCari.getText()));
        btnTampilSemua.addActionListener(e -> {
            txtCari.setText("");
            tampilkanData("");
        });

        tblIuran.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblIuran.getSelectedRow() != -1) {
                int row = tblIuran.getSelectedRow();
                selectedIdPembayaran = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
                String namaAnggota = tableModel.getValueAt(row, 1).toString();
                for (int i = 0; i < cmbAnggota.getItemCount(); i++) {
                    if (cmbAnggota.getItemAt(i).nama.equals(namaAnggota)) {
                        cmbAnggota.setSelectedIndex(i);
                        break;
                    }
                }
                cmbBulan.setSelectedItem(tableModel.getValueAt(row, 3).toString());
                txtTahun.setText(tableModel.getValueAt(row, 4).toString());
                txtTanggalBayar.setText(tableModel.getValueAt(row, 5).toString());
                txtNominal.setText(tableModel.getValueAt(row, 6).toString());
                txtKeterangan.setText(tableModel.getValueAt(row, 7) != null ? tableModel.getValueAt(row, 7).toString() : "");
            }
        });
    }

    private void loadAnggota() {
        cmbAnggota.removeAllItems();
        String sql = "SELECT a.id_anggota, a.nama_anggota, j.nama_paket, j.nominal_wajib " +
                     "FROM anggota a JOIN jenis_arisan j ON a.id_jenis = j.id_jenis " +
                     "WHERE a.status_aktif = 'Aktif' ORDER BY a.nama_anggota";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                cmbAnggota.addItem(new AnggotaItem(
                    rs.getInt("id_anggota"),
                    rs.getString("nama_anggota"),
                    rs.getString("nama_paket"),
                    rs.getDouble("nominal_wajib")
                ));
            }
            isiNominalDefaultPaket();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat daftar anggota: " + ex.getMessage());
        }
    }

    private void isiNominalDefaultPaket() {
        AnggotaItem item = (AnggotaItem) cmbAnggota.getSelectedItem();
        if (item != null && selectedIdPembayaran == 0) {
            txtNominal.setText(String.valueOf((long) item.nominalWajib));
        }
    }

    private void simpan(boolean isEdit) {
        if (isEdit && selectedIdPembayaran == 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris data pada tabel terlebih dahulu untuk mengubah.");
            return;
        }

        AnggotaItem item = (AnggotaItem) cmbAnggota.getSelectedItem();
        if (item == null) {
            JOptionPane.showMessageDialog(this, "Data anggota belum tersedia.");
            return;
        }

        int tahun;
        try {
            tahun = Integer.parseInt(txtTahun.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Tahun harus berupa angka (contoh: 2026).", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Date tglBayar;
        try {
            tglBayar = Date.valueOf(txtTanggalBayar.getText().trim());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Format tanggal bayar harus YYYY-MM-DD.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        PembayaranIuran p = new PembayaranIuran();
        if (isEdit) p.setIdPembayaran(selectedIdPembayaran);
        p.setIdAnggota(item.id);
        p.setBulanIuran(cmbBulan.getSelectedItem().toString());
        p.setTahunIuran(tahun);
        p.setTanggalBayar(tglBayar);
        p.setKeterangan(txtKeterangan.getText().trim());

        String hasil = controller.simpanData(p, txtNominal.getText(), isEdit);
        if ("SUKSES".equals(hasil)) {
            JOptionPane.showMessageDialog(this, isEdit ? "Data berhasil diubah." : "Data berhasil ditambahkan.");
            resetPilihan();
            tampilkanData(txtCari.getText());
        } else {
            JOptionPane.showMessageDialog(this, hasil, "Validasi / Gagal Simpan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void hapusData() {
        if (selectedIdPembayaran == 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris data pada tabel terlebih dahulu untuk menghapus.");
            return;
        }

        if ("Petugas".equalsIgnoreCase(Session.currentRole)) {
            JOptionPane.showMessageDialog(
                this,
                "Akses ditolak: Petugas tidak memiliki izin menghapus data pembayaran iuran.",
                "Hak Akses",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin menghapus data pembayaran ID " + selectedIdPembayaran + "?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM pembayaran_iuran WHERE id_pembayaran = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, selectedIdPembayaran);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data pembayaran berhasil dihapus.");
            resetPilihan();
            tampilkanData(txtCari.getText());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menghapus data: " + ex.getMessage());
        }
    }

    private void tampilkanData(String keyword) {
        tableModel.setRowCount(0);
        try {
            List<PembayaranIuran> list = controller.cari(keyword);
            for (PembayaranIuran p : list) {
                tableModel.addRow(new Object[]{
                    p.getIdPembayaran(),
                    p.getNamaAnggota(),
                    p.getNamaPaket(),
                    p.getBulanIuran(),
                    p.getTahunIuran(),
                    p.getTanggalBayar(),
                    p.getNominal(),
                    p.getKeterangan()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Pencarian gagal. Periksa koneksi database.", "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetPilihan() {
        selectedIdPembayaran = 0;
        tblIuran.clearSelection();
        txtKeterangan.setText("");
        isiNominalDefaultPaket();
    }

    private static class AnggotaItem {
        final int id;
        final String nama;
        final String paket;
        final double nominalWajib;

        AnggotaItem(int id, String nama, String paket, double nominalWajib) {
            this.id = id;
            this.nama = nama;
            this.paket = paket;
            this.nominalWajib = nominalWajib;
        }

        @Override
        public String toString() {
            return nama + " (" + paket + ")";
        }
    }
}