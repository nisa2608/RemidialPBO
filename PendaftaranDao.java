package klinik.dao;

import klinik.exception.DataTidakDitemukanException;
import klinik.model.Dokter;
import klinik.model.Pasien;
import klinik.model.Pendaftaran;
import klinik.util.DBConnection;
import klinik.util.LogFile;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk transaksi Pendaftaran (kunjungan pasien).
 * Melakukan JOIN ke tabel pasien dan dokter untuk membentuk object lengkap.
 */
public class PendaftaranDao implements CrudDao<Pendaftaran> {

    private static final String BASE_SELECT =
            "SELECT p.id_pendaftaran, p.waktu_daftar, p.keluhan, p.status, " +
            "ps.id_pasien, ps.nama AS nama_pasien, ps.jenis_kelamin AS jk_pasien, ps.no_telepon AS telp_pasien, " +
            "ps.tanggal_lahir, ps.alamat, ps.golongan_darah, " +
            "dk.id_dokter, dk.nama AS nama_dokter, dk.jenis_kelamin AS jk_dokter, dk.no_telepon AS telp_dokter, " +
            "dk.spesialisasi, dk.jadwal_praktik " +
            "FROM pendaftaran p " +
            "JOIN pasien ps ON p.id_pasien = ps.id_pasien " +
            "JOIN dokter dk ON p.id_dokter = dk.id_dokter ";

    @Override
    public void tambah(Pendaftaran p) throws SQLException {
        String sql = "INSERT INTO pendaftaran (id_pendaftaran, id_pasien, id_dokter, waktu_daftar, keluhan, status) VALUES (?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getIdPendaftaran());
            ps.setString(2, p.getPasien().getId());
            ps.setString(3, p.getDokter().getId());
            ps.setTimestamp(4, Timestamp.valueOf(p.getWaktuDaftar()));
            ps.setString(5, p.getKeluhan());
            ps.setString(6, p.getStatus());
            ps.executeUpdate();
            LogFile.tulisLog("Tambah pendaftaran: " + p.getIdPendaftaran());
        }
    }

    @Override
    public void ubah(Pendaftaran p) throws SQLException, DataTidakDitemukanException {
        cariById(p.getIdPendaftaran());
        String sql = "UPDATE pendaftaran SET id_pasien=?, id_dokter=?, waktu_daftar=?, keluhan=?, status=? WHERE id_pendaftaran=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getPasien().getId());
            ps.setString(2, p.getDokter().getId());
            ps.setTimestamp(3, Timestamp.valueOf(p.getWaktuDaftar()));
            ps.setString(4, p.getKeluhan());
            ps.setString(5, p.getStatus());
            ps.setString(6, p.getIdPendaftaran());
            ps.executeUpdate();
            LogFile.tulisLog("Ubah pendaftaran: " + p.getIdPendaftaran());
        }
    }

    @Override
    public void hapus(String id) throws SQLException, DataTidakDitemukanException {
        cariById(id);
        String sql = "DELETE FROM pendaftaran WHERE id_pendaftaran=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
            LogFile.tulisLog("Hapus pendaftaran: " + id);
        }
    }

    @Override
    public Pendaftaran cariById(String id) throws SQLException, DataTidakDitemukanException {
        String sql = BASE_SELECT + " WHERE p.id_pendaftaran=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        throw new DataTidakDitemukanException("Pendaftaran dengan ID " + id + " tidak ditemukan.");
    }

    @Override
    public List<Pendaftaran> cariByKeyword(String keyword) throws SQLException {
        List<Pendaftaran> hasil = new ArrayList<>();
        String sql = BASE_SELECT + " WHERE ps.nama LIKE ? OR dk.nama LIKE ? OR p.status LIKE ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            ps.setString(3, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(mapRow(rs));
            }
        }
        return hasil;
    }

    @Override
    public List<Pendaftaran> tampilkanSemua() throws SQLException {
        List<Pendaftaran> hasil = new ArrayList<>();
        String sql = BASE_SELECT + " ORDER BY p.waktu_daftar DESC";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) hasil.add(mapRow(rs));
        }
        return hasil;
    }

    private Pendaftaran mapRow(ResultSet rs) throws SQLException {
        Pasien pasien = new Pasien(
                rs.getString("id_pasien"),
                rs.getString("nama_pasien"),
                rs.getString("jk_pasien"),
                rs.getString("telp_pasien"),
                rs.getDate("tanggal_lahir").toLocalDate(),
                rs.getString("alamat"),
                rs.getString("golongan_darah")
        );
        Dokter dokter = new Dokter(
                rs.getString("id_dokter"),
                rs.getString("nama_dokter"),
                rs.getString("jk_dokter"),
                rs.getString("telp_dokter"),
                rs.getString("spesialisasi"),
                rs.getString("jadwal_praktik")
        );
        return new Pendaftaran(
                rs.getString("id_pendaftaran"),
                pasien,
                dokter,
                rs.getTimestamp("waktu_daftar").toLocalDateTime(),
                rs.getString("keluhan"),
                rs.getString("status")
        );
    }
}
