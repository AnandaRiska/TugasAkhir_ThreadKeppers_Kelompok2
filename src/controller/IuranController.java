package controller;

import dao.IuranDAO;
import model.PembayaranIuran;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

public class IuranController {
    private final IuranDAO dao = new IuranDAO();

    public String simpanData(PembayaranIuran p, String nominalText, boolean isEdit) {
        // 1. Validasi kolom wajib tidak kosong/spasi
        if (p.getBulanIuran() == null || p.getBulanIuran().trim().isEmpty()) {
            return "Bulan iuran wajib dipilih.";
        }
        if (p.getTanggalBayar() == null) {
            return "Tanggal bayar wajib diisi.";
        }

        // 2. Validasi nominal bukan huruf, nol, atau negatif
        double nominal;
        try {
            nominal = Double.parseDouble(nominalText.trim());
            if (nominal <= 0) {
                return "Nominal iuran harus lebih besar dari 0 (tidak boleh nol atau negatif).";
            }
        } catch (NumberFormatException e) {
            return "Nominal harus berupa angka yang valid.";
        }
        p.setNominal(nominal);

        // 3. Validasi anti iuran ganda pada bulan & tahun yang sama
        try {
            int excludeId = isEdit ? p.getIdPembayaran() : 0;
            if (dao.isIuranGanda(p.getIdAnggota(), p.getBulanIuran(), p.getTahunIuran(), excludeId)) {
                return "Gagal: Anggota tersebut sudah membayar iuran pada bulan " + p.getBulanIuran() + " " + p.getTahunIuran() + ".";
            }

            if (isEdit) {
                dao.ubah(p);
            } else {
                dao.tambah(p);
            }
            return "SUKSES";
        } catch (SQLException ex) {
            return "Kesalahan database: " + ex.getMessage();
        }
    }

    // Validasi hak akses role sebelum menghapus data
    public String hapusData(int idPembayaran, String roleUser) {
        if (!"Admin".equalsIgnoreCase(roleUser)) {
            return "Akses ditolak: Hanya peran Admin yang berhak menghapus data pembayaran.";
        }
        try {
            dao.hapus(idPembayaran);
            return "SUKSES";
        } catch (SQLException ex) {
            return "Gagal menghapus data: " + ex.getMessage();
        }
    }

    public List<PembayaranIuran> cari(String keyword) throws SQLException {
        return dao.cariByNama(keyword);
    }

    public List<PembayaranIuran> laporan(Date awal, Date akhir) throws SQLException {
        return dao.getLaporanByTanggal(awal, akhir);
    }
}