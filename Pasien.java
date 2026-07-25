package klinik.model;

import java.time.LocalDate;

/**
 * Pasien extends Orang (INHERITANCE).
 * Menambahkan atribut spesifik pasien serta meng-override method peran.
 */
public class Pasien extends Orang {

    private LocalDate tanggalLahir;
    private String alamat;
    private String golonganDarah;

    public Pasien(String id, String nama, String jenisKelamin, String noTelepon,
                   LocalDate tanggalLahir, String alamat, String golonganDarah) {
        super(id, nama, jenisKelamin, noTelepon);
        this.tanggalLahir = tanggalLahir;
        this.alamat = alamat;
        this.golonganDarah = golonganDarah;
    }

    public LocalDate getTanggalLahir() {
        return tanggalLahir;
    }

    public void setTanggalLahir(LocalDate tanggalLahir) {
        this.tanggalLahir = tanggalLahir;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public String getGolonganDarah() {
        return golonganDarah;
    }

    public void setGolonganDarah(String golonganDarah) {
        this.golonganDarah = golonganDarah;
    }

    /**
     * Implementasi method abstrak dari Orang (POLYMORPHISM).
     */
    @Override
    public String getPeran() {
        return "Pasien";
    }

    /**
     * Menghitung umur pasien berdasarkan tanggal lahir.
     */
    public int hitungUmur() {
        if (tanggalLahir == null) return 0;
        return LocalDate.now().getYear() - tanggalLahir.getYear();
    }
}
