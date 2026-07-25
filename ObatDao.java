package klinik.dao;

import klinik.exception.DataTidakDitemukanException;
import klinik.model.Obat;
import klinik.util.DBConnection;
import klinik.util.LogFile;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ObatDao implements CrudDao<Obat> {

    @Override
    public void tambah(Obat o) throws SQLException {
        String sql = "INSERT INTO obat (kode_obat, nama_obat, satuan, harga_satuan, stok) VALUES (?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, o.getKodeObat());
            ps.setString(2, o.getNamaObat());
            ps.setString(3, o.getSatuan());
            ps.setDouble(4, o.getHargaSatuan());
            ps.setInt(5, o.getStok());
            ps.executeUpdate();
            LogFile.tulisLog("Tambah obat: " + o.getKodeObat() + " - " + o.getNamaObat());
        }
    }

    @Override
    public void ubah(Obat o) throws SQLException, DataTidakDitemukanException {
        cariById(o.getKodeObat());
        String sql = "UPDATE obat SET nama_obat=?, satuan=?, harga_satuan=?, stok=? WHERE kode_obat=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, o.getNamaObat());
            ps.setString(2, o.getSatuan());
            ps.setDouble(3, o.getHargaSatuan());
            ps.setInt(4, o.getStok());
            ps.setString(5, o.getKodeObat());
            ps.executeUpdate();
            LogFile.tulisLog("Ubah obat: " + o.getKodeObat());
        }
    }

    @Override
    public void hapus(String id) throws SQLException, DataTidakDitemukanException {
        cariById(id);
        String sql = "DELETE FROM obat WHERE kode_obat=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
            LogFile.tulisLog("Hapus obat: " + id);
        }
    }

    @Override
    public Obat cariById(String id) throws SQLException, DataTidakDitemukanException {
        String sql = "SELECT * FROM obat WHERE kode_obat=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        throw new DataTidakDitemukanException("Obat dengan kode " + id + " tidak ditemukan.");
    }

    @Override
    public List<Obat> cariByKeyword(String keyword) throws SQLException {
        List<Obat> hasil = new ArrayList<>();
        String sql = "SELECT * FROM obat WHERE nama_obat LIKE ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(mapRow(rs));
            }
        }
        return hasil;
    }

    @Override
    public List<Obat> tampilkanSemua() throws SQLException {
        List<Obat> hasil = new ArrayList<>();
        String sql = "SELECT * FROM obat ORDER BY nama_obat";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) hasil.add(mapRow(rs));
        }
        return hasil;
    }

    private Obat mapRow(ResultSet rs) throws SQLException {
        return new Obat(
                rs.getString("kode_obat"),
                rs.getString("nama_obat"),
                rs.getString("satuan"),
                rs.getDouble("harga_satuan"),
                rs.getInt("stok")
        );
    }
}
