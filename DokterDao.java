package klinik.dao;

import klinik.exception.DataTidakDitemukanException;
import klinik.model.Dokter;
import klinik.util.DBConnection;
import klinik.util.LogFile;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DokterDao implements CrudDao<Dokter> {

    @Override
    public void tambah(Dokter d) throws SQLException {
        String sql = "INSERT INTO dokter (id_dokter, nama, jenis_kelamin, no_telepon, spesialisasi, jadwal_praktik) VALUES (?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, d.getId());
            ps.setString(2, d.getNama());
            ps.setString(3, d.getJenisKelamin());
            ps.setString(4, d.getNoTelepon());
            ps.setString(5, d.getSpesialisasi());
            ps.setString(6, d.getJadwalPraktik());
            ps.executeUpdate();
            LogFile.tulisLog("Tambah dokter: " + d.getId() + " - " + d.getNama());
        }
    }

    @Override
    public void ubah(Dokter d) throws SQLException, DataTidakDitemukanException {
        cariById(d.getId());
        String sql = "UPDATE dokter SET nama=?, jenis_kelamin=?, no_telepon=?, spesialisasi=?, jadwal_praktik=? WHERE id_dokter=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, d.getNama());
            ps.setString(2, d.getJenisKelamin());
            ps.setString(3, d.getNoTelepon());
            ps.setString(4, d.getSpesialisasi());
            ps.setString(5, d.getJadwalPraktik());
            ps.setString(6, d.getId());
            ps.executeUpdate();
            LogFile.tulisLog("Ubah dokter: " + d.getId());
        }
    }

    @Override
    public void hapus(String id) throws SQLException, DataTidakDitemukanException {
        cariById(id);
        String sql = "DELETE FROM dokter WHERE id_dokter=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
            LogFile.tulisLog("Hapus dokter: " + id);
        }
    }

    @Override
    public Dokter cariById(String id) throws SQLException, DataTidakDitemukanException {
        String sql = "SELECT * FROM dokter WHERE id_dokter=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        throw new DataTidakDitemukanException("Dokter dengan ID " + id + " tidak ditemukan.");
    }

    @Override
    public List<Dokter> cariByKeyword(String keyword) throws SQLException {
        List<Dokter> hasil = new ArrayList<>();
        String sql = "SELECT * FROM dokter WHERE nama LIKE ? OR spesialisasi LIKE ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(mapRow(rs));
            }
        }
        return hasil;
    }

    @Override
    public List<Dokter> tampilkanSemua() throws SQLException {
        List<Dokter> hasil = new ArrayList<>();
        String sql = "SELECT * FROM dokter ORDER BY nama";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) hasil.add(mapRow(rs));
        }
        return hasil;
    }

    private Dokter mapRow(ResultSet rs) throws SQLException {
        return new Dokter(
                rs.getString("id_dokter"),
                rs.getString("nama"),
                rs.getString("jenis_kelamin"),
                rs.getString("no_telepon"),
                rs.getString("spesialisasi"),
                rs.getString("jadwal_praktik")
        );
    }
}
