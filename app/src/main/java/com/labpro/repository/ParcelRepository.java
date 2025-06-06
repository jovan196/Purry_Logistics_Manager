package com.labpro.repository;

import com.labpro.datastore.DataStoreAdapter;
import com.labpro.parsel.Parcel;

public class ParcelRepository extends GenericRepository<Parcel> {
    public ParcelRepository(String path, DataStoreAdapter dataStoreAdapter) {
        super(path, Parcel[].class, dataStoreAdapter);
    }

    public Parcel findById(String id) {
        return findAll().stream()
                .filter(p -> p.getId().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }
}
