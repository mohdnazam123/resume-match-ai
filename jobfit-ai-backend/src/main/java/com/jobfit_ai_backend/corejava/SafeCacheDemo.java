package com.jobfit_ai_backend.corejava;

import com.jobfit_ai_backend.corejava.util.SafeCache;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class SafeCacheDemo {

    static void pause(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    static void runConcurrently(int threads, Runnable task) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch go = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < threads; i++) {
            futures.add(pool.submit(() -> {
                ready.countDown();
                go.await();
                task.run();
                return null;
            }));
        }
        ready.await();
        go.countDown();
        for (Future<?> f : futures) {
            f.get();
        }
        pool.shutdown();
        pool.awaitTermination(5, TimeUnit.SECONDS);
    }

    public static void main(String[] args) throws Exception {

        // 1. 30 threads, same key
        SafeCache<String, String> cache = new SafeCache<>();
        runConcurrently(30, () -> cache.get("jd-1", k -> {
            pause(50);
            return "ai-result";
        }));
        System.out.println("1: loads = " + cache.loads() + ", hits = " + cache.hits());

        // 2. Ab cache mein hai, naya loader chalega hi nahi
        String value = cache.get("jd-1", k -> "naya");
        System.out.println("2: value = " + value + ", hits = " + cache.hits());

        // 3. Alag-alag keys
        SafeCache<String, String> other = new SafeCache<>();
        other.get("a", String::toUpperCase);
        other.get("b", String::toUpperCase);
        other.get("c", String::toUpperCase);
        other.get("a", String::toUpperCase);
        System.out.println("3: loads = " + other.loads() + ", hits = " + other.hits());

        // 4. Null loader
        try {
            cache.get("jd-2", null);
        } catch (IllegalArgumentException e) {
            System.out.println("4: " + e.getMessage());
        }
    }
}