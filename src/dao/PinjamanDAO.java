package dao;

import config.KoneksiDB;
import model.Pinjaman;
import java.sql.*;

public class PinjamanDAO {
    public void simpanPinjaman(Pinjaman pj) throws SQLException {
        pj.hitungPotongan(); // Pastikan potongan 3% atau 5% dihitung sebelum simpan
        String sql = "INSERT INTO pinjaman (nama_peminjam, status_peminjam, id_anggota, tanggal_pinjam, jumlah_pinjaman, persen_bunga, potongan_bunga, dana_diterima, lama_bulan) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pj.getNamaPeminjam());
            ps.setString(2, pj.getStatusPeminjam());
            if (pj.getIdAnggota() != null) {
                ps.setInt(3, pj.getIdAnggota());
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.setDate(4, pj.getTanggalPinjam());
            ps.setDouble(5, pj.getJumlahPinjaman());
            ps.setDouble(6, pj.getPersenBunga());
            ps.setDouble(7, pj.getPotonganBunga());
            ps.setDouble(8, pj.getDanaDiterima());
            ps.setInt(9, pj.getLamaBulan());
            ps.executeUpdate();
        }
    }
}