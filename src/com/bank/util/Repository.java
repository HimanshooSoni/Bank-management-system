package com.bank.util;

import java.util.List;
import java.util.Optional;

/**
 * Generic Repository Interface.
 * Demonstrates: Generics (<T, ID>), Interface design, Optional usage
 */
public interface Repository<T, ID> {

    void save(T entity);

    Optional<T> findById(ID id);

    List<T> findAll();

    void delete(ID id);

    boolean exists(ID id);

    int count();
}
