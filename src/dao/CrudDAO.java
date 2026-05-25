package dao;

import java.util.List;

/**
 * CrudDAO - Generic interface enforcing CRUD contract for all DAO classes.
 * Demonstrates OOP interface use as required by the project.
 *
 * @param <T> The entity/model type
 */
public interface CrudDAO<T> {
    void add(T entity) throws Exception;
    void update(T entity) throws Exception;
    void delete(int id) throws Exception;
    T getById(int id) throws Exception;
    List<T> getAll() throws Exception;
}
