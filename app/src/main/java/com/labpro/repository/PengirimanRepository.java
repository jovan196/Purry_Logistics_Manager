package com.labpro.repository;

// import com.labpro.courier.Courier;
import java.util.ArrayList;
import java.util.List;

import com.labpro.datastore.DataStoreAdapter;
import com.labpro.datastore.JSONDataStoreAdapter;
import com.labpro.parsel.Parcel;
import com.labpro.pengiriman.Pengiriman;

public class PengirimanRepository extends GenericRepository<Pengiriman> {
    private static PengirimanRepository instance;

    public PengirimanRepository(String path, DataStoreAdapter dataStoreAdapter) {
        super(path, Pengiriman[].class, dataStoreAdapter);
    }

    public static PengirimanRepository getInstance() {
        if (instance == null) {
            instance = new PengirimanRepository("data/pengiriman.json", new JSONDataStoreAdapter());
        }
        return instance;
    }

    public Pengiriman findById(String id) {
        return findAll().stream()
                .filter(p -> p.getIdPengiriman().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    public void add(Pengiriman pengiriman) {
        List<Pengiriman> allPengiriman = new ArrayList<>(findAll());
        allPengiriman.add(pengiriman);
        saveAll(allPengiriman);
    }    public void update(Pengiriman pengiriman) {
        List<Pengiriman> allPengiriman = new ArrayList<>(findAll());
        for (int i = 0; i < allPengiriman.size(); i++) {
            if (allPengiriman.get(i).getIdPengiriman().equals(pengiriman.getIdPengiriman())) {
                allPengiriman.set(i, pengiriman);
                break;
            }
        }
        saveAll(allPengiriman);
    }

    public void updateParsel(String pengirimanId, Parcel parsel) {
        Pengiriman pengiriman = findById(pengirimanId);
        if (pengiriman != null) {
            pengiriman.tambahParsel(parsel);
            update(pengiriman);
        }
    }public boolean remove(String id) {
        List<Pengiriman> allPengiriman = new ArrayList<>(findAll());
        boolean removed = allPengiriman.removeIf(p -> p.getIdPengiriman().equals(id));
        if (removed) {
            saveAll(allPengiriman);
        }
        return removed;
    }
}
