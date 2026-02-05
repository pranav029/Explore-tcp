package org.example;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class KVStore {
    private final Map<String, byte[]> store;

    public KVStore() {
        store = new ConcurrentHashMap<>();
    }

    public byte[] get(String key) {
        if (!store.containsKey(key))
            return StringUtil.ERROR_MARKER.getBytes();
        return store.get(key);
    }

    public void set(String key, byte[] value) {
        store.put(key, value);
    }
}
