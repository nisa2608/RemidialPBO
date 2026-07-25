package klinik.exception;

/**
 * Custom checked exception.
 * Dilempar ketika data (pasien/dokter/obat/pendaftaran) yang dicari
 * tidak ditemukan di database (EXCEPTION HANDLING).
 */
public class DataTidakDitemukanException extends Exception {

    public DataTidakDitemukanException(String message) {
        super(message);
    }

    public DataTidakDitemukanException(String message, Throwable cause) {
        super(message, cause);
    }
}
