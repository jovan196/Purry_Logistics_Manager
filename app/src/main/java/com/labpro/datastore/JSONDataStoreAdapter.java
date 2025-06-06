package com.labpro.datastore;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class JSONDataStoreAdapter implements DataStoreAdapter {
    private final ObjectMapper objectMapper = new ObjectMapper();
    public JSONDataStoreAdapter() {
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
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