package klinik.util;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Kelas utilitas untuk mencatat aktivitas aplikasi ke file teks (FILE HANDLING).
 * Setiap aksi penting (login, tambah, ubah, hapus data) dicatat ke log_aktivitas.txt
 * sehingga ada jejak audit sederhana.
 */
public class LogFile {

    private static final String NAMA_FILE = "log_aktivitas.txt";

    public static void tulisLog(String aktivitas) {
        String waktu = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
        // true -> mode append, supaya log lama tidak tertimpa
        try (FileWriter fw = new FileWriter(NAMA_FILE, true);
             PrintWriter pw = new PrintWriter(fw)) {
            pw.println("[" + waktu + "] " + aktivitas);
        } catch (IOException e) {
            System.err.println("Gagal menulis log: " + e.getMessage());
        }
    }
}
