package klinik.model;

/**
 * Dokter extends Orang (INHERITANCE).
 */
public class Dokter extends Orang {

    private String spesialisasi;
    private String jadwalPraktik;

    public Dokter(String id, String nama, String jenisKelamin, String noTelepon,
                   String spesialisasi, String jadwalPraktik) {
        super(id, nama, jenisKelamin, noTelepon);
        this.spesialisasi = spesialisasi;
        this.jadwalPraktik = jadwalPraktik;
    }

    public String getSpesialisasi() {
        return spesialisasi;
    }

    public void setSpesialisasi(String spesialisasi) {
        this.spesialisasi = spesialisasi;
    }

    public String getJadwalPraktik() {
        return jadwalPraktik;
    }

    public void setJadwalPraktik(String jadwalPraktik) {
        this.jadwalPraktik = jadwalPraktik;
    }

    /**
     * Implementasi method abstrak dari Orang (POLYMORPHISM).
     */
    @Override
    public String getPeran() {
        return "Dokter - " + spesialisasi;
    }
}
