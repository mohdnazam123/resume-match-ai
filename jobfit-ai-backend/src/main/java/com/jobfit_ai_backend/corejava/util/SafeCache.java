package com.jobfit_ai_backend.corejava.util;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

public class SafeCache<K, V> {

    private final Map<K, V> cache = new ConcurrentHashMap<>();
    private final AtomicInteger calls = new AtomicInteger();
    private final AtomicInteger loads = new AtomicInteger();

    public V get(K key, Function<K, V> loader) {
        if (key == null || loader == null) {
            throw new IllegalArgumentException("key aur loader null nahi ho sakte");
        }
        calls.incrementAndGet();

        V v = cache.get(key);
        if (v == null) {
            loads.incrementAndGet();
            v = loader.apply(key);
            cache.put(key, v);
        }
        return v;
    }

    public int hits() {
        return calls.get() - loads.get();
    }

    public int loads() {
        return loads.get();
    }
}