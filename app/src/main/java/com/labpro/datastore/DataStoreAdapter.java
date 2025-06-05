package com.labpro.datastore;

import java.util.List;

public interface DataStoreAdapter {
    <T> void saveList(String path, List<T> data, Class<T[]> clazz);
    <T> List<T> loadList(String path, Class<T[]> clazz);
}
