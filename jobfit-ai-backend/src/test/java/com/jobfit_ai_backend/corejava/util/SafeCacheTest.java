package com.jobfit_ai_backend.corejava.util;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SafeCacheTest {

    @RepeatedTest(5)
    @Timeout(10)
    void sameKeyLoadsOnlyOnceUnderConcurrency() throws Exception {
        SafeCache<String, String> cache = new SafeCache<>();

        ConcurrencyTestSupport.runConcurrently(30, () -> cache.get("jd-1", k -> {
            ConcurrencyTestSupport.pause(50);
            return "ai-result";
        }));

        assertEquals(1, cache.loads());
        assertEquals(29, cache.hits());
    }

    @Test
    void differentKeysLoadSeparately() {
        SafeCache<String, String> cache = new SafeCache<>();
        assertEquals("A", cache.get("a", String::toUpperCase));
        cache.get("b", String::toUpperCase);
        cache.get("c", String::toUpperCase);
        cache.get("a", String::toUpperCase);

        assertEquals(3, cache.loads());
        assertEquals(1, cache.hits());
    }

    @Test
    void failedLoadIsNotCached() {
        SafeCache<String, String> cache = new SafeCache<>();

        assertThrows(IllegalStateException.class, () -> cache.get("k", x -> {
            throw new IllegalStateException("boom");
        }));

        assertEquals("ok", cache.get("k", x -> "ok"));
        assertEquals(2, cache.loads());
        assertEquals(0, cache.hits());
    }

    @Test
    void nullResultIsNotCached() {
        SafeCache<String, String> cache = new SafeCache<>();
        assertNull(cache.get("k", x -> null));
        assertNull(cache.get("k", x -> null));
        assertEquals(2, cache.loads());
    }

    @Test
    void nullKeyIsRejected() {
        SafeCache<String, String> cache = new SafeCache<>();
        assertThrows(IllegalArgumentException.class, () -> cache.get(null, k -> "x"));
    }

    @Test
    void nullLoaderIsRejected() {
        SafeCache<String, String> cache = new SafeCache<>();
        assertThrows(IllegalArgumentException.class, () -> cache.get("k", null));
    }
}