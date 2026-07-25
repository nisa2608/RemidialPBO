package klinik.dao;

import klinik.exception.DataTidakDitemukanException;
import klinik.model.Pasien;
import klinik.util.DBConnection;
import klinik.util.LogFile;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementasi CrudDao untuk entity Pasien (POLYMORPHISM: implements interface generic).
 * Menggunakan Collection (ArrayList) untuk menampung hasil query.
 */
public class PasienDao implements CrudDao<Pasien> {

    @Override
    public void tambah(Pasien p) throws SQLException {
        String sql = "INSERT INTO pasien (id_pasien, nama, jenis_kelamin, no_telepon, tanggal_lahir, alamat, golongan_darah) VALUES (?,?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getId());
            ps.setString(2, p.getNama());
            ps.setString(3, p.getJenisKelamin());
            ps.setString(4, p.getNoTelepon());
            ps.setDate(5, Date.valueOf(p.getTanggalLahir()));
            ps.setString(6, p.getAlamat());
            ps.setString(7, p.getGolonganDarah());
            ps.executeUpdate();
            LogFile.tulisLog("Tambah pasien: " + p.getId() + " - " + p.getNama());
        }
    }

    @Override
    public void ubah(Pasien p) throws SQLException, DataTidakDitemukanException {
        cariById(p.getId()); // memastikan data ada, jika tidak akan lempar exception
        String sql = "UPDATE pasien SET nama=?, jenis_kelamin=?, no_telepon=?, tanggal_lahir=?, alamat=?, golongan_darah=? WHERE id_pasien=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getJenisKelamin());
            ps.setString(3, p.getNoTelepon());
            ps.setDate(4, Date.valueOf(p.getTanggalLahir()));
            ps.setString(5, p.getAlamat());
            ps.setString(6, p.getGolonganDarah());
            ps.setString(7, p.getId());
            ps.executeUpdate();
            LogFile.tulisLog("Ubah pasien: " + p.getId());
        }
    }

    @Override
    public void hapus(String id) throws SQLException, DataTidakDitemukanException {
        cariById(id);
        String sql = "DELETE FROM pasien WHERE id_pasien=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
            LogFile.tulisLog("Hapus pasien: " + id);
        }
    }

    @Override
    public Pasien cariById(String id) throws SQLException, DataTidakDitemukanException {
        String sql = "SELECT * FROM pasien WHERE id_pasien=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        throw new DataTidakDitemukanException("Pasien dengan ID " + id + " tidak ditemukan.");
    }

    @Override
    public List<Pasien> cariByKeyword(String keyword) throws SQLException {
        List<Pasien> hasil = new ArrayList<>();
        String sql = "SELECT * FROM pasien WHERE nama LIKE ? OR id_pasien LIKE ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(mapRow(rs));
                }
            }
        }
        return hasil;
    }

    @Override
    public List<Pasien> tampilkanSemua() throws SQLException {
        List<Pasien> hasil = new ArrayList<>();
        String sql = "SELECT * FROM pasien ORDER BY nama";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                hasil.add(mapRow(rs));
            }
        }
        return hasil;
    }

    private Pasien mapRow(ResultSet rs) throws SQLException {
        LocalDate tgl = rs.getDate("tanggal_lahir").toLocalDate();
        return new Pasien(
                rs.getString("id_pasien"),
                rs.getString("nama"),
                rs.getString("jenis_kelamin"),
                rs.getString("no_telepon"),
                tgl,
                rs.getString("alamat"),
                rs.getString("golongan_darah")
        );
    }
}
