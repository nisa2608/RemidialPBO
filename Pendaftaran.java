package klinik.model;

import java.time.LocalDateTime;

/**
 * Class Pendaftaran - merepresentasikan transaksi kunjungan pasien ke dokter.
 * Class ini menghubungkan Pasien dan Dokter (relasi antar object / komposisi),
 * dan menjadi dasar tabel transaksi pada database.
 */
public class Pendaftaran {

    private String idPendaftaran;
    private Pasien pasien;
    private Dokter dokter;
    private LocalDateTime waktuDaftar;
    private String keluhan;
    private String status; // Menunggu, Diperiksa, Selesai

    public Pendaftaran(String idPendaftaran, Pasien pasien, Dokter dokter,
                        LocalDateTime waktuDaftar, String keluhan, String status) {
        this.idPendaftaran = idPendaftaran;
        this.pasien = pasien;
        this.dokter = dokter;
        this.waktuDaftar = waktuDaftar;
        this.keluhan = keluhan;
        this.status = status;
    }

    public String getIdPendaftaran() {
        return idPendaftaran;
    }

    public void setIdPendaftaran(String idPendaftaran) {
        this.idPendaftaran = idPendaftaran;
    }

    public Pasien getPasien() {
        return pasien;
    }

    public void setPasien(Pasien pasien) {
        this.pasien = pasien;
    }

    public Dokter getDokter() {
        return dokter;
    }

    public void setDokter(Dokter dokter) {
        this.dokter = dokter;
    }

    public LocalDateTime getWaktuDaftar() {
        return waktuDaftar;
    }

    public void setWaktuDaftar(LocalDateTime waktuDaftar) {
        this.waktuDaftar = waktuDaftar;
    }

    public String getKeluhan() {
        return keluhan;
    }

    public void setKeluhan(String keluhan) {
        this.keluhan = keluhan;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return idPendaftaran + " | " + pasien.getNama() + " -> " + dokter.getNama()
                + " | " + status;
    }
}
