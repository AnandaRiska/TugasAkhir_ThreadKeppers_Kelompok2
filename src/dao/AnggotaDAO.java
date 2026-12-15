package dao;

import config.KoneksiDB;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AnggotaDAO {

    public static class PaketItem {
        public final int idJenis;
        public final String namaPaket;
        public final double nominalWajib;
        public final int maksAnggota;

        public PaketItem(int idJenis, String namaPaket, double nominalWajib, int maksAnggota) {
            this.idJenis = idJenis;
            this.namaPaket = namaPaket;
            this.nominalWajib = nominalWajib;
            this.maksAnggota = maksAnggota;
        }

        @Override
        public String toString() {
            return namaPaket + " (Maks " + maksAnggota + " orang)";
        }
    }

    public List<PaketItem> getDaftarPaket() throws SQLException {
        List<PaketItem> list = new ArrayList<>();
        String sql = "SELECT id_jenis, nama_paket, nominal_wajib, maks_anggota FROM jenis_arisan ORDER BY id_jenis";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new PaketItem(
                    rs.getInt("id_jenis"),
                    rs.getString("nama_paket"),
                    rs.getDouble("nominal_wajib"),
                    rs.getInt("maks_anggota")
                ));
            }
        }
        return list;
    }

    // Hitung jumlah anggota aktif pada paket tertentu
    public int hitungAnggotaAktifByPaket(int idJenis) throws SQLException {
        String sql = "SELECT COUNT(*) FROM anggota WHERE id_jenis = ? AND status_aktif = 'Aktif'";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idJenis);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    // Tambah anggota baru ke database
    public void tambahAnggota(String namaAnggota, String noHp, int idJenis) throws SQLException {
        String sql = "INSERT INTO anggota (nama_anggota, no_hp, id_jenis, status_aktif) VALUES (?, ?, ?, 'Aktif')";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaAnggota.trim());
            ps.setString(2, noHp.trim());
            ps.setInt(3, idJenis);
            ps.executeUpdate();
        }
    }

    // Ambil semua data anggota untuk ditampilkan di tabel
    public List<Object[]> getSemuaAnggota() throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT a.id_anggota, a.nama_anggota, a.no_hp, j.nama_paket, a.status_aktif " +
                     "FROM anggota a JOIN jenis_arisan j ON a.id_jenis = j.id_jenis " +
                     "ORDER BY a.id_anggota DESC";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getInt("id_anggota"),
                    rs.getString("nama_anggota"),
                    rs.getString("no_hp"),
                    rs.getString("nama_paket"),
                    rs.getString("status_aktif")
                });
            }
        }
        return list;
    }
}