package com.labpro.repository;

import com.labpro.datastore.DataStoreAdapter;
import com.labpro.datastore.JSONDataStoreAdapter;
import com.labpro.pengiriman.Pengiriman;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PengirimanRepository implements Repository<Pengiriman> {
    private static PengirimanRepository instance;
    private final GenericRepository<Pengiriman> genericRepository;
    
    private static final String DATA_FILE_PATH = "data/pengiriman.json";

    private PengirimanRepository() {
        this.genericRepository = new GenericRepository<>(DATA_FILE_PATH, Pengiriman[].class, new JSONDataStoreAdapter());
    }

    public static synchronized PengirimanRepository getInstance() {
        if (instance == null) {
            instance = new PengirimanRepository();
        }
        return instance;
    }

    @Override
    public List<Pengiriman> findAll() {
        return new ArrayList<>(genericRepository.findAll()); 
    }

    @Override
    public void saveAll(List<Pengiriman> entities) {
        genericRepository.saveAll(entities);
    }
    
    public void add(Pengiriman pengiriman) {
        List<Pengiriman> currentList = findAll();
        if (currentList.stream().anyMatch(p -> p.getIdPengiriman().equals(pengiriman.getIdPengiriman()))) {
            throw new IllegalArgumentException("Gagal menambah: Pengiriman dengan ID " + pengiriman.getIdPengiriman() + " sudah ada.");
        }
        currentList.add(pengiriman);
        saveAll(currentList);
    }

    public void update(Pengiriman pengirimanToUpdate) {
        List<Pengiriman> currentList = findAll();
        String idToUpdate = pengirimanToUpdate.getIdPengiriman();
        for (int i = 0; i < currentList.size(); i++) {
            if (currentList.get(i).getIdPengiriman().equals(idToUpdate)) {
                currentList.set(i, pengirimanToUpdate);
                saveAll(currentList);
                return;
            }
        }
        throw new IllegalArgumentException("Gagal update: Pengiriman dengan ID " + idToUpdate + " tidak ditemukan.");
    }

    public boolean remove(String id) {
        List<Pengiriman> currentList = findAll();
        int initialSize = currentList.size();
        currentList.removeIf(p -> p.getIdPengiriman().equals(id));
        boolean removed = currentList.size() < initialSize;
        if (removed) {
            saveAll(currentList);
        }
        return removed;
    }
    
    public Optional<Pengiriman> findById(String id) {
        return findAll().stream()
                .filter(p -> p.getIdPengiriman() != null && p.getIdPengiriman().equals(id))
                .findFirst();
    }
}
