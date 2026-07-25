package klinik.model;

/**
 * Class Obat - class mandiri (bukan turunan Orang) untuk melengkapi
 * syarat minimal 5 class dalam aplikasi.
 * Menerapkan ENCAPSULATION penuh (semua field private).
 */
public class Obat {

    private String kodeObat;
    private String namaObat;
    private String satuan;
    private double hargaSatuan;
    private int stok;

    public Obat(String kodeObat, String namaObat, String satuan, double hargaSatuan, int stok) {
        this.kodeObat = kodeObat;
        this.namaObat = namaObat;
        this.satuan = satuan;
        this.hargaSatuan = hargaSatuan;
        this.stok = stok;
    }

    public String getKodeObat() {
        return kodeObat;
    }

    public void setKodeObat(String kodeObat) {
        this.kodeObat = kodeObat;
    }

    public String getNamaObat() {
        return namaObat;
    }

    public void setNamaObat(String namaObat) {
        this.namaObat = namaObat;
    }

    public String getSatuan() {
        return satuan;
    }

    public void setSatuan(String satuan) {
        this.satuan = satuan;
    }

    public double getHargaSatuan() {
        return hargaSatuan;
    }

    public void setHargaSatuan(double hargaSatuan) {
        if (hargaSatuan >= 0) {
            this.hargaSatuan = hargaSatuan;
        }
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }

    /**
     * Mengurangi stok saat obat dipakai dalam pendaftaran/transaksi.
     */
    public void kurangiStok(int jumlah) {
        if (jumlah > 0 && jumlah <= stok) {
            stok -= jumlah;
        }
    }

    @Override
    public String toString() {
        return namaObat + " (" + satuan + ") - Rp" + hargaSatuan + " | Stok: " + stok;
    }
}
