package dao;

import model.AbstractEntity;

import java.sql.SQLException;
import java.util.List;

public interface CrudRepository<T extends AbstractEntity> {

    void insert(T entity) throws SQLException;

    boolean update(T entity) throws SQLException;

    boolean delete(int id) throws SQLException;

    T findById(int id) throws SQLException;

    List<T> findAll() throws SQLException;
}
