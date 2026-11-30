package org.delcom.usernamespringbootcashflow.adapter.repository;

import org.delcom.usernamespringbootcashflow.domain.repository.IRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

/** Implementasi generik in-memory (untuk unit test). */
public abstract class InMemoryRepository<T> implements IRepository<T, Integer> {

    protected final Map<Integer, T> store = new LinkedHashMap<>();
    private int sequence = 0;

    protected abstract int idOf(T entity);

    protected abstract T withId(T entity, int id);

    @Override
    public synchronized T save(T entity) {
        T toStore = entity;
        int id = idOf(entity);
        if (id == 0) {
            id = ++sequence;
            toStore = withId(entity, id);
        }
        store.put(id, toStore);
        return toStore;
    }

    @Override
    public synchronized Optional<T> findById(Integer id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public synchronized List<T> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public synchronized List<T> findBy(Predicate<T> predicate) {
        return store.values().stream().filter(predicate).toList();
    }

    @Override
    public synchronized boolean deleteById(Integer id) {
        return store.remove(id) != null;
    }
}
