package com.labpro.repository;

import com.labpro.courier.Courier; 
import com.labpro.datastore.DataStoreAdapter;

public class CourierRepository extends GenericRepository<Courier> {
    public CourierRepository(String pathToFile, DataStoreAdapter dataStoreAdapter) {
        super(pathToFile, Courier[].class, dataStoreAdapter);
    }

    public Courier findByName(String name) {
        return findAll().stream()
                .filter(c -> c.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public Courier findById(String id) {
        return findAll().stream()
                .filter(c -> c.getId() != null && c.getId().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }
}