package com.justin.eventops.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface DaoService<T, ID> {
    ID insert(T entity) throws SQLException;
    boolean update(T entity) throws SQLException;
    boolean deleteById(ID id) throws SQLException;
    Optional<T> findById(ID id) throws SQLException;
    List<T> findAll() throws SQLException;
}