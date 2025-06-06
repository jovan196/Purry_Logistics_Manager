package com.labpro.repository;

import com.labpro.datastore.DataStoreAdapter;

// import java.util.ArrayList;
import java.util.List;

public class GenericRepository<T> implements Repository<T> {
    protected final String path;
    protected final Class<T[]> clazz;
    protected final DataStoreAdapter dataStoreAdapter;

    public GenericRepository(String path, Class<T[]> clazz, DataStoreAdapter dataStoreAdapter) {
        this.path = path;
        this.clazz = clazz;
        this.dataStoreAdapter = dataStoreAdapter;
    }
    @Override
    public List<T> findAll() {
        return dataStoreAdapter.loadList(path, clazz);
    }
    @Override
    public void saveAll(List<T> entities) {
        dataStoreAdapter.saveList(path, entities, clazz);
    }
}