package com.labpro.repository;

// import com.labpro.datastore.JSONDataStoreAdapter;
import com.labpro.datastore.DataStoreAdapter;
import com.labpro.pengiriman.TrackingPengiriman;

import java.util.ArrayList;
import java.util.List;

public class TrackingPengirimanRepository {
    private String path;
    private DataStoreAdapter dataStore;
    public TrackingPengirimanRepository(String path, DataStoreAdapter dataStore) {
        this.path = path;
        this.dataStore = dataStore;
    }
    public List<TrackingPengiriman> findAll() {
        return dataStore.loadList(path, TrackingPengiriman[].class);
    }
    public void saveAll(List<TrackingPengiriman> data) {
        dataStore.saveList(path, data, TrackingPengiriman[].class);
    }
    public void save(TrackingPengiriman tracking) {
        List<TrackingPengiriman> data = findAll();
        data.add(tracking);
        saveAll(data);
    }

    public List<TrackingPengiriman> findByPengirimanId(String pengirimanId) {
        List<TrackingPengiriman> result = new ArrayList<>();
        for (TrackingPengiriman log : findAll()) {
            if (log.getIdPengiriman().equals(pengirimanId)) {
                result.add(log);
            }
        }
        return result;
    }
}