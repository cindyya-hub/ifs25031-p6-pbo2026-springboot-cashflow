package org.delcom.usernamespringbootcashflow.domain.repository;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/** Port generik CRUD. Entity dengan id 0 dianggap baru (insert), selain itu update. */
public interface IRepository<T, ID> {

    T save(T entity);

    Optional<T> findById(ID id);

    List<T> findAll();

    List<T> findBy(Predicate<T> predicate);

    boolean deleteById(ID id);
}
