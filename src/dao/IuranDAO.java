package dao;

import config.KoneksiDB;
import model.PembayaranIuran;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class IuranDAO {

    // Cek iuran ganda untuk anggota yang sama pada bulan & tahun yang sama
    public boolean isIuranGanda(int idAnggota, String bulan, int tahun, int excludeIdPembayaran) throws SQLException {
        String sql = "SELECT COUNT(*) FROM pembayaran_iuran WHERE id_anggota = ? AND bulan_iuran = ? AND tahun_iuran = ? AND id_pembayaran != ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAnggota);
            ps.setString(2, bulan);
            ps.setInt(3, tahun);
            ps.setInt(4, excludeIdPembayaran);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        }
        return false;
    }

    public void tambah(PembayaranIuran p) throws SQLException {
        String sql = "INSERT INTO pembayaran_iuran (id_anggota, bulan_iuran, tahun_iuran, tanggal_bayar, nominal, keterangan) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.getIdAnggota());
            ps.setString(2, p.getBulanIuran());
            ps.setInt(3, p.getTahunIuran());
            ps.setDate(4, p.getTanggalBayar());
            ps.setDouble(5, p.getNominal());
            ps.setString(6, p.getKeterangan());
            ps.executeUpdate();
        }
    }

    public void ubah(PembayaranIuran p) throws SQLException {
        String sql = "UPDATE pembayaran_iuran SET id_anggota=?, bulan_iuran=?, tahun_iuran=?, tanggal_bayar=?, nominal=?, keterangan=? WHERE id_pembayaran=?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.getIdAnggota());
            ps.setString(2, p.getBulanIuran());
            ps.setInt(3, p.getTahunIuran());
            ps.setDate(4, p.getTanggalBayar());
            ps.setDouble(5, p.getNominal());
            ps.setString(6, p.getKeterangan());
            ps.setInt(7, p.getIdPembayaran());
            ps.executeUpdate();
        }
    }

    public void hapus(int idPembayaran) throws SQLException {
        String sql = "DELETE FROM pembayaran_iuran WHERE id_pembayaran = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPembayaran);
            ps.executeUpdate();
        }
    }

    // Search berdasarkan nama anggota (kosongkan keyword untuk Tampilkan Semua)
    public List<PembayaranIuran> cariByNama(String keyword) throws SQLException {
        List<PembayaranIuran> list = new ArrayList<>();
        String sql = "SELECT p.*, a.nama_anggota, j.nama_paket " +
                     "FROM pembayaran_iuran p " +
                     "JOIN anggota a ON p.id_anggota = a.id_anggota " +
                     "JOIN jenis_arisan j ON a.id_jenis = j.id_jenis " +
                     "WHERE a.nama_anggota LIKE ? ORDER BY p.tanggal_bayar DESC";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword.trim() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    // Report berdasarkan rentang tanggal bayar
    public List<PembayaranIuran> getLaporanByTanggal(Date tglAwal, Date tglAkhir) throws SQLException {
        List<PembayaranIuran> list = new ArrayList<>();
        String sql = "SELECT p.*, a.nama_anggota, j.nama_paket " +
                     "FROM pembayaran_iuran p " +
                     "JOIN anggota a ON p.id_anggota = a.id_anggota " +
                     "JOIN jenis_arisan j ON a.id_jenis = j.id_jenis " +
                     "WHERE p.tanggal_bayar BETWEEN ? AND ? ORDER BY p.tanggal_bayar ASC";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, tglAwal);
            ps.setDate(2, tglAkhir);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private PembayaranIuran mapRow(ResultSet rs) throws SQLException {
        PembayaranIuran p = new PembayaranIuran();
        p.setIdPembayaran(rs.getInt("id_pembayaran"));
        p.setIdAnggota(rs.getInt("id_anggota"));
        p.setNamaAnggota(rs.getString("nama_anggota"));
        p.setNamaPaket(rs.getString("nama_paket"));
        p.setBulanIuran(rs.getString("bulan_iuran"));
        p.setTahunIuran(rs.getInt("tahun_iuran"));
        p.setTanggalBayar(rs.getDate("tanggal_bayar"));
        p.setNominal(rs.getDouble("nominal"));
        p.setKeterangan(rs.getString("keterangan"));
        return p;
    }
}