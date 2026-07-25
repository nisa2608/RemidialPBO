package klinik.model;

/**
 * Abstract class Orang.
 * Menjadi superclass bagi Pasien dan Dokter (konsep INHERITANCE).
 * Semua atribut bersifat private dengan akses melalui getter/setter (ENCAPSULATION).
 */
public abstract class Orang {

    private String id;
    private String nama;
    private String jenisKelamin;
    private String noTelepon;

    public Orang(String id, String nama, String jenisKelamin, String noTelepon) {
        this.id = id;
        this.nama = nama;
        this.jenisKelamin = jenisKelamin;
        this.noTelepon = noTelepon;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        // validasi sederhana menggunakan String method (trim, isEmpty)
        if (nama != null && !nama.trim().isEmpty()) {
            this.nama = nama.trim();
        }
    }

    public String getJenisKelamin() {
        return jenisKelamin;
    }

    public void setJenisKelamin(String jenisKelamin) {
        this.jenisKelamin = jenisKelamin;
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }

    /**
     * Method abstrak: setiap turunan Orang WAJIB mendefinisikan
     * peran/perannya masing-masing (dimanfaatkan untuk POLYMORPHISM).
     */
    public abstract String getPeran();

    /**
     * Method yang akan di-override oleh subclass (POLYMORPHISM - method overriding).
     */
    @Override
    public String toString() {
        return String.format("[%s] %s (%s) - %s", getPeran(), nama, jenisKelamin, noTelepon);
    }
}
