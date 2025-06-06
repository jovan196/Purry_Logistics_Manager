package com.labpro.datastore;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

public class JSONDataStoreAdapter implements DataStoreAdapter {
    private final ObjectMapper objectMapper = new ObjectMapper();
    public JSONDataStoreAdapter() {
        // Register JavaTime module and configure to ignore unknown properties
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }
    @Override
    public <T> void saveList(String path, List<T> data, Class<T[]> clazz) {
        try {
            ensureDirectoryExists(path);
            objectMapper.writeValue(new File(path), data);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    @Override
    public <T> List<T> loadList(String path, Class<T[]> clazz) {
        try {
            File file = new File(path);
            if (!file.exists()) {
                // Jika file belum ada, buat file kosong
                ensureDirectoryExists(path);
                objectMapper.writeValue(file, new ArrayList<>());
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