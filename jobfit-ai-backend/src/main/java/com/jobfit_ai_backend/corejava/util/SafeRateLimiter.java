package com.jobfit_ai_backend.corejava.util;

import java.util.concurrent.atomic.AtomicInteger;

public class SafeRateLimiter {

    private final int limit;
    private final AtomicInteger used = new AtomicInteger();

    public SafeRateLimiter(int limit) {
        if (limit <= 0) {
            throw new IllegalArgumentException("Limit 0 se bada hona chahiye");
        }
        this.limit = limit;
    }

    public boolean allow() {
        while (true) {
            int current = used.get();
            if (current >= limit) {
                return false;
            }
            if (used.compareAndSet(current, current + 1)) {
                return true;
            }
        }
    }

    public int remaining() {
        return Math.max(0, limit - used.get());
    }
}