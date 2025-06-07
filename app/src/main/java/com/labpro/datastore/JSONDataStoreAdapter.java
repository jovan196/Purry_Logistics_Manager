package com.labpro.datastore;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature; // <-- JANGAN LUPA IMPORT INI
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class JSONDataStoreAdapter implements DataStoreAdapter {
    private final ObjectMapper objectMapper;

    public JSONDataStoreAdapter() {
        this.objectMapper = new ObjectMapper();
        
        // Daftarkan modul untuk menangani tipe java.time (LocalDateTime, dll.)
        this.objectMapper.registerModule(new JavaTimeModule());
        
        // **** TAMBAHKAN BARIS KRUSIAL INI ****
        // Ini memaksa Jackson untuk menulis tanggal sebagai String (misal: "2025-06-07T19:00:00")
        // bukan sebagai array angka [2025, 6, 7, ...].
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }
    
    @Override
    public <T> void saveList(String path, List<T> data, Class<T[]> clazz) {
        try {
            ensureDirectoryExists(path);
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(new File(path), data); // Opsional: writerWithDefaultPrettyPrinter() agar JSON rapi
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    @Override
    public <T> List<T> loadList(String path, Class<T[]> clazz) {
        try {
            File file = new File(path);
            if (!file.exists() || file.length() == 0) { // Cek juga jika file kosong
                // Jika file belum ada atau kosong, buat file dengan array JSON kosong
                ensureDirectoryExists(path);
                Files.write(Paths.get(path), "[]".getBytes());
                return new ArrayList<>();
            }

            T[] array = objectMapper.readValue(file, clazz);
            return new ArrayList<>(Arrays.asList(array));
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    private void ensureDirectoryExists(String path) throws IOException {
        File file = new File(path);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            Files.createDirectories(Paths.get(parent.getPath()));
        }
    }
}