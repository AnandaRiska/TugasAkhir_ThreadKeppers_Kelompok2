package model;

import java.sql.Date;

public class PembayaranIuran {
    private int idPembayaran;
    private int idAnggota;
    private String namaAnggota; // Untuk tampilan tabel JOIN
    private String namaPaket;
    private String bulanIuran;
    private int tahunIuran;
    private Date tanggalBayar;
    private double nominal;
    private String keterangan;

    // Getter & Setter lengkap
    public int getIdPembayaran() { return idPembayaran; }
    public void setIdPembayaran(int idPembayaran) { this.idPembayaran = idPembayaran; }
    public int getIdAnggota() { return idAnggota; }
    public void setIdAnggota(int idAnggota) { this.idAnggota = idAnggota; }
    public String getNamaAnggota() { return namaAnggota; }
    public void setNamaAnggota(String namaAnggota) { this.namaAnggota = namaAnggota; }
    public String getNamaPaket() { return namaPaket; }
    public void setNamaPaket(String namaPaket) { this.namaPaket = namaPaket; }
    public String getBulanIuran() { return bulanIuran; }
    public void setBulanIuran(String bulanIuran) { this.bulanIuran = bulanIuran; }
    public int getTahunIuran() { return tahunIuran; }
    public void setTahunIuran(int tahunIuran) { this.tahunIuran = tahunIuran; }
    public Date getTanggalBayar() { return tanggalBayar; }
    public void setTanggalBayar(Date tanggalBayar) { this.tanggalBayar = tanggalBayar; }
    public double getNominal() { return nominal; }
    public void setNominal(double nominal) { this.nominal = nominal; }
    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }
}