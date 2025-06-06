package com.labpro.repository;

import com.labpro.datastore.DataStoreAdapter; 
import com.labpro.datastore.JSONDataStoreAdapter; 

import java.util.List;

public class GenericRepository<T> implements Repository<T> {
    protected final String pathToFile;
    protected final Class<T[]> entityArrayClass;
    protected final DataStoreAdapter dataStoreAdapter;

    public GenericRepository(String pathToFile, Class<T[]> entityArrayClass) {
        this.pathToFile = pathToFile;
        this.entityArrayClass = entityArrayClass;
        this.dataStoreAdapter = new JSONDataStoreAdapter(); 
    }
    
    public GenericRepository(String pathToFile, Class<T[]> entityArrayClass, DataStoreAdapter dataStoreAdapter) {
        this.pathToFile = pathToFile;
        this.entityArrayClass = entityArrayClass;
        this.dataStoreAdapter = dataStoreAdapter;
    }

    @Override 
    public List<T> findAll() {
        return dataStoreAdapter.loadList(pathToFile, entityArrayClass);
    }

    @Override 
    public void saveAll(List<T> entities) {
        dataStoreAdapter.saveList(pathToFile, entities, entityArrayClass);
    }
}