package model;

import java.sql.Date;

public class Pinjaman {
    private int idPinjaman;
    private String namaPeminjam;
    private String statusPeminjam; // "Anggota" atau "Non-Anggota"
    private Integer idAnggota;
    private Date tanggalPinjam;
    private double jumlahPinjaman;
    private double persenBunga;
    private double potonganBunga;
    private double danaDiterima;
    private int lamaBulan;
    private String statusLunas;

    // Hitung otomatis potongan 3% (Anggota) atau 5% (Non-Anggota) per bulan
    public void hitungPotongan() {
        if ("Anggota".equalsIgnoreCase(this.statusPeminjam)) {
            this.persenBunga = 3.0;
        } else {
            this.persenBunga = 5.0;
        }
        this.potonganBunga = this.jumlahPinjaman * (this.persenBunga / 100.0) * this.lamaBulan;
        this.danaDiterima = this.jumlahPinjaman - this.potonganBunga;
    }

    // Getter & Setter lengkap
    public int getIdPinjaman() { return idPinjaman; }
    public void setIdPinjaman(int idPinjaman) { this.idPinjaman = idPinjaman; }
    public String getNamaPeminjam() { return namaPeminjam; }
    public void setNamaPeminjam(String namaPeminjam) { this.namaPeminjam = namaPeminjam; }
    public String getStatusPeminjam() { return statusPeminjam; }
    public void setStatusPeminjam(String statusPeminjam) { this.statusPeminjam = statusPeminjam; }
    public Integer getIdAnggota() { return idAnggota; }
    public void setIdAnggota(Integer idAnggota) { this.idAnggota = idAnggota; }
    public Date getTanggalPinjam() { return tanggalPinjam; }
    public void setTanggalPinjam(Date tanggalPinjam) { this.tanggalPinjam = tanggalPinjam; }
    public double getJumlahPinjaman() { return jumlahPinjaman; }
    public void setJumlahPinjaman(double jumlahPinjaman) { this.jumlahPinjaman = jumlahPinjaman; }
    public double getPersenBunga() { return persenBunga; }
    public double getPotonganBunga() { return potonganBunga; }
    public double getDanaDiterima() { return danaDiterima; }
    public int getLamaBulan() { return lamaBulan; }
    public void setLamaBulan(int lamaBulan) { this.lamaBulan = lamaBulan; }
    public String getStatusLunas() { return statusLunas; }
    public void setStatusLunas(String statusLunas) { this.statusLunas = statusLunas; }
}