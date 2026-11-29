package dao;

import model.AbstractEntity;

import java.sql.SQLException;
import java.util.List;

/**
 * Kontrak CRUD generik untuk semua DAO. DAO hanya berurusan dengan SQL/JDBC;
 * SQLException diteruskan ke service agar diterjemahkan menjadi pesan bisnis.
 *
 * @param <T> tipe entity
 */
public interface CrudRepository<T extends AbstractEntity> {

    /** Menyimpan entity baru dan mengisi id hasil generate ke objek. */
    void insert(T entity) throws SQLException;

    boolean update(T entity) throws SQLException;

    boolean delete(int id) throws SQLException;

    /** @return entity, atau null jika tidak ditemukan */
    T findById(int id) throws SQLException;

    List<T> findAll() throws SQLException;
}
