package klinik.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Kelas utilitas untuk membuka koneksi ke database MySQL "db_klinik".
 * Sesuaikan USER dan PASSWORD dengan konfigurasi MySQL di komputer Anda.
 */
public class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/db_klinik?useSSL=false&serverTimezone=Asia/Jakarta";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // isi sesuai password MySQL Anda

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL (mysql-connector-j) tidak ditemukan di classpath.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
