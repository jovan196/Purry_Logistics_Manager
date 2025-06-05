package com.labpro.repository;

import com.labpro.datastore.DataStoreAdapter;
import com.labpro.courier.Courier;

public class CourierRepository extends GenericRepository<Courier> {
    public CourierRepository(String path, DataStoreAdapter dataStoreAdapter) {
        super(path, Courier[].class, dataStoreAdapter);
    }

    public Courier findByName(String name) {
        return findAll().stream()
                .filter(c -> c.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }
}