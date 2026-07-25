package klinik.dao;

import klinik.exception.DataTidakDitemukanException;
import java.sql.SQLException;
import java.util.List;

/**
 * Interface generic untuk operasi CRUD (konsep INTERFACE).
 * Setiap DAO (PasienDao, DokterDao, ObatDao, PendaftaranDao) mengimplementasikan
 * interface ini dengan caranya masing-masing -> POLYMORPHISM.
 *
 * @param <T> tipe entity/model yang ditangani DAO
 */
public interface CrudDao<T> {

    void tambah(T data) throws SQLException;

    void ubah(T data) throws SQLException, DataTidakDitemukanException;

    void hapus(String id) throws SQLException, DataTidakDitemukanException;

    T cariById(String id) throws SQLException, DataTidakDitemukanException;

    List<T> cariByKeyword(String keyword) throws SQLException;

    List<T> tampilkanSemua() throws SQLException;
}
