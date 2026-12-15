package view;

import config.KoneksiDB;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.sql.*;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.*;

public class LaporanForm extends JFrame {
    private final JTextField txtTglAwal = new JTextField("2026-12-01", 12);
    private final JTextField txtTglAkhir = new JTextField("2026-12-31", 12);
    private final JEditorPane editorLaporan = new JEditorPane();

    public LaporanForm() {
        setTitle("Laporan Pembayaran Iuran - Thread Keepers");
        setSize(880, 620);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
        muatLaporan();
    }

    private void initComponents() {
        setLayout(new BorderLayout(8, 8));

        // Panel atas tanpa tombol "Tampilkan Laporan"
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        topPanel.add(new JLabel("Tanggal Awal (YYYY-MM-DD):"));
        topPanel.add(txtTglAwal);
        topPanel.add(new JLabel("Tanggal Akhir (YYYY-MM-DD):"));
        topPanel.add(txtTglAkhir);

        add(topPanel, BorderLayout.NORTH);

        editorLaporan.setContentType("text/html");
        editorLaporan.setEditable(false);
        add(new JScrollPane(editorLaporan), BorderLayout.CENTER);

        // Otomatis muat ulang laporan saat Enter ditekan atau fokus keluar dari field tanggal
        txtTglAwal.addActionListener(e -> muatLaporan());
        txtTglAkhir.addActionListener(e -> muatLaporan());

        FocusAdapter onFocusLost = new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                muatLaporan();
            }
        };
        txtTglAwal.addFocusListener(onFocusLost);
        txtTglAkhir.addFocusListener(onFocusLost);
    }

    private void muatLaporan() {
        String tglAwalStr = txtTglAwal.getText().trim();
        String tglAkhirStr = txtTglAkhir.getText().trim();

        Date tglAwal;
        Date tglAkhir;
        try {
            tglAwal = Date.valueOf(tglAwalStr);
            tglAkhir = Date.valueOf(tglAkhirStr);
        } catch (IllegalArgumentException ex) {
            editorLaporan.setText(
                "<html><body style='font-family:SansSerif;padding:16px;'>" +
                "<p style='color:#b91c1c;'><b>Format tanggal tidak valid.</b> Gunakan format <b>YYYY-MM-DD</b>.</p>" +
                "</body></html>"
            );
            return;
        }

        NumberFormat rupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        StringBuilder rowsHtml = new StringBuilder();
        int jumlahCatatan = 0;
        double totalNominal = 0;

        String sql = "SELECT p.tanggal_bayar, a.nama_anggota, j.nama_paket, " +
                     "p.bulan_iuran, p.tahun_iuran, p.nominal " +
                     "FROM pembayaran_iuran p " +
                     "JOIN anggota a ON p.id_anggota = a.id_anggota " +
                     "JOIN jenis_arisan j ON a.id_jenis = j.id_jenis " +
                     "WHERE p.tanggal_bayar BETWEEN ? AND ? " +
                     "ORDER BY p.tanggal_bayar ASC, p.id_pembayaran ASC";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, tglAwal);
            ps.setDate(2, tglAkhir);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    jumlahCatatan++;
                    double nominal = rs.getDouble("nominal");
                    totalNominal += nominal;

                    rowsHtml.append("<tr>")
                            .append("<td style='padding:6px 10px;border:1px solid #333;'>").append(jumlahCatatan).append("</td>")
                            .append("<td style='padding:6px 10px;border:1px solid #333;'>").append(rs.getDate("tanggal_bayar")).append("</td>")
                            .append("<td style='padding:6px 10px;border:1px solid #333;'>").append(escapeHtml(rs.getString("nama_anggota"))).append("</td>")
                            .append("<td style='padding:6px 10px;border:1px solid #333;'>").append(escapeHtml(rs.getString("nama_paket"))).append("</td>")
                            .append("<td style='padding:6px 10px;border:1px solid #333;'>")
                            .append(escapeHtml(rs.getString("bulan_iuran"))).append(" ").append(rs.getInt("tahun_iuran"))
                            .append("</td>")
                            .append("<td style='padding:6px 10px;border:1px solid #333;text-align:right;'>").append(rupiah.format(nominal)).append("</td>")
                            .append("</tr>");
                }
            }

            if (jumlahCatatan == 0) {
                rowsHtml.append("<tr><td colspan='6' style='padding:10px;border:1px solid #333;text-align:center;'>")
                        .append("Tidak ada data pembayaran iuran pada rentang tanggal tersebut.")
                        .append("</td></tr>");
            }

            String html = "<html><body style='font-family:SansSerif;padding:18px;color:#111;'>" +
                          "<h2 style='margin:0 0 4px 0;'>LAPORAN PEMBAYARAN IURAN ANGGOTA</h2>" +
                          "<div style='color:#374151;margin-bottom:14px;'>" +
                          "Kelompok Thread Keepers | Periode: <b>" + escapeHtml(tglAwalStr) + "</b> s/d <b>" + escapeHtml(tglAkhirStr) + "</b>" +
                          "</div>" +
                          "<table style='width:100%;border-collapse:collapse;margin-bottom:16px;'>" +
                          "<tr style='background:#f3f4f6;'>" +
                          "<th style='padding:7px 10px;border:1px solid #333;'>No</th>" +
                          "<th style='padding:7px 10px;border:1px solid #333;'>Tanggal Bayar</th>" +
                          "<th style='padding:7px 10px;border:1px solid #333;'>Nama Anggota</th>" +
                          "<th style='padding:7px 10px;border:1px solid #333;'>Paket</th>" +
                          "<th style='padding:7px 10px;border:1px solid #333;'>Periode Iuran</th>" +
                          "<th style='padding:7px 10px;border:1px solid #333;'>Nominal</th>" +
                          "</tr>" +
                          rowsHtml +
                          "</table>" +
                          "<div style='font-size:13px;'>" +
                          "<div><b>Jumlah Catatan Pembayaran:</b> " + jumlahCatatan + "</div>" +
                          "<div><b>Total Nominal Iuran Diterima:</b> " + rupiah.format(totalNominal) + "</div>" +
                          "</div>" +
                          "</body></html>";

            editorLaporan.setText(html);
            editorLaporan.setCaretPosition(0);
        } catch (SQLException ex) {
            editorLaporan.setText(
                "<html><body style='font-family:SansSerif;padding:16px;'>" +
                "<p style='color:#b91c1c;'><b>Gagal memuat laporan:</b> " + escapeHtml(ex.getMessage()) + "</p>" +
                "</body></html>"
            );
        }
    }

    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;");
    }
}