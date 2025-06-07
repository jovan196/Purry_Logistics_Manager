package com.labpro.repository;

import java.util.List;
import com.labpro.datastore.DataStoreAdapter;
import com.labpro.datastore.JSONDataStoreAdapter;
import com.labpro.parsel.Parcel;
import com.labpro.pengiriman.Pengiriman;

public class PengirimanRepository extends GenericRepository<Pengiriman> {
    private static PengirimanRepository instance;
    private List<Pengiriman> pengirimanEntities;

    private PengirimanRepository(String path, DataStoreAdapter dataStoreAdapter) {
        super(path, Pengiriman[].class, dataStoreAdapter);
        this.pengirimanEntities = super.findAll();
    }

    public static PengirimanRepository getInstance() {
        if (instance == null) {
            instance = new PengirimanRepository("data/pengiriman.json", new JSONDataStoreAdapter());
        }
        return instance;
    }

    @Override
    public List<Pengiriman> findAll() {
        return this.pengirimanEntities;
    }


    public Pengiriman findById(String id) {
        if (id == null) return null;
        return this.pengirimanEntities.stream()
                .filter(p -> id.equalsIgnoreCase(p.getIdPengiriman()))
                .findFirst()
                .orElse(null);
    }

    public void add(Pengiriman pengiriman) {
        this.pengirimanEntities.add(pengiriman);
        super.saveAll(this.pengirimanEntities); 
    }

    public void update(Pengiriman pengiriman) {
        for (int i = 0; i < this.pengirimanEntities.size(); i++) {
            if (this.pengirimanEntities.get(i).getIdPengiriman().equals(pengiriman.getIdPengiriman())) {
                this.pengirimanEntities.set(i, pengiriman);
                super.saveAll(this.pengirimanEntities);
                return;
            }
        }
    }

    public boolean remove(String id) {
        boolean removed = this.pengirimanEntities.removeIf(p -> p.getIdPengiriman().equals(id));
        if (removed) {
            super.saveAll(this.pengirimanEntities);
        }
        return removed;
    }
    
    public void updateParsel(String pengirimanId, Parcel parsel) {
        Pengiriman pengiriman = findById(pengirimanId);
        if (pengiriman != null) {
            pengiriman.tambahParsel(parsel);
            update(pengiriman);
        }
    }
}