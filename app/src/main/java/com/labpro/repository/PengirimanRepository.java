package com.labpro.repository;

// import com.labpro.courier.Courier;
import com.labpro.datastore.DataStoreAdapter;
// import com.labpro.datastore.JSONDataStoreAdapter;
import com.labpro.pengiriman.Pengiriman;

// import java.util.List;

public class PengirimanRepository extends GenericRepository<Pengiriman> {
    public PengirimanRepository(String path, DataStoreAdapter dataStoreAdapter) {
        super(path, Pengiriman[].class, dataStoreAdapter);
    }

    public Pengiriman findById(String id) {
        return findAll().stream()
                .filter(p -> p.getIdPengiriman().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }
}
