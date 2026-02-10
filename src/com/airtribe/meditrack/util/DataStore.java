package com.airtribe.meditrack.util;

import java.util.*;

public class DataStore<T> {

    private final Map<Integer, T> store = new HashMap<>();

    public void add(int id, T value) {
        store.put(id, value);
    }

    public T get(int id) {
        return store.get(id);
    }

    public T remove(int id) {
        return store.remove(id);
    }

    public Collection<T> getAll() {
        return store.values();
    }

    public boolean containsId(int id) {
        return store.containsKey(id);
    }

    public Set<Integer> keys() {
        return store.keySet();
    }
}