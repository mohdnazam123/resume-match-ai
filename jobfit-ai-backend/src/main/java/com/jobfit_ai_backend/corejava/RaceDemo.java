package com.jobfit_ai_backend.corejava;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class RaceDemo {

    static final int THREADS = 100;
    static final int PER_THREAD = 10_000;
    static final int EXPECTED = THREADS * PER_THREAD;

    // Saare threads ko ek saath chhodta hai, taaki race pakki ho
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

    static void pause(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // ---------- Counters ----------
    static class UnsafeCounter {
        int count;
        void inc() { count++; }
    }

    static class SyncCounter {
        private int count;
        synchronized void inc() { count++; }
        synchronized int get() { return count; }
    }

    static class AtomicCounter {
        private final AtomicInteger count = new AtomicInteger();
        void inc() { count.incrementAndGet(); }
        int get() { return count.get(); }
    }

    static class MisusedAtomicCounter {
        private final AtomicInteger count = new AtomicInteger();
        void inc() { count.set(count.get() + 1); }
        int get() { return count.get(); }
    }

    static class WrongLockCounter {
        private int count;
        void inc() {
            synchronized (new Object()) {
                count++;
            }
        }
    }

    // ---------- Rate limiters (limit 3) ----------
    static final int LIMIT = 3;

    static class BadLimiter {
        private int count;
        boolean allow() {
            if (count < LIMIT) {
                pause(5);
                count++;
                return true;
            }
            return false;
        }
    }

    static class SyncLimiter {
        private int count;
        synchronized boolean allow() {
            if (count < LIMIT) {
                pause(5);
                count++;
                return true;
            }
            return false;
        }
    }

    static class AtomicLimiter {
        private final AtomicInteger count = new AtomicInteger();
        boolean allow() {
            return count.incrementAndGet() <= LIMIT;
        }
    }

    static int countAllowed(java.util.function.BooleanSupplier limiter, int callers) throws Exception {
        AtomicInteger allowed = new AtomicInteger();
        runConcurrently(callers, () -> {
            if (limiter.getAsBoolean()) {
                allowed.incrementAndGet();
            }
        });
        return allowed.get();
    }

    public static void main(String[] args) throws Exception {

        // 1. Plain int
        UnsafeCounter unsafe = new UnsafeCounter();
        runConcurrently(THREADS, () -> {
            for (int i = 0; i < PER_THREAD; i++) {
                unsafe.inc();
            }
        });
        System.out.println("1: plain int -> got " + unsafe.count + " (expected " + EXPECTED + ")");

        // 2. synchronized
        SyncCounter sync = new SyncCounter();
        runConcurrently(THREADS, () -> {
            for (int i = 0; i < PER_THREAD; i++) {
                sync.inc();
            }
        });
        System.out.println("2: synchronized -> " + sync.get());

        // 3. AtomicInteger
        AtomicCounter atomic = new AtomicCounter();
        runConcurrently(THREADS, () -> {
            for (int i = 0; i < PER_THREAD; i++) {
                atomic.inc();
            }
        });
        System.out.println("3: AtomicInteger -> " + atomic.get());

        // 4. Atomic ka galat use: get() phir set() do alag kaam hain
        MisusedAtomicCounter misused = new MisusedAtomicCounter();
        runConcurrently(THREADS, () -> {
            for (int i = 0; i < PER_THREAD; i++) {
                misused.inc();
            }
        });
        System.out.println("4: atomic get+set -> got " + misused.get() + " (expected " + EXPECTED + ")");

        // 5. Galat object par lock
        WrongLockCounter wrong = new WrongLockCounter();
        runConcurrently(THREADS, () -> {
            for (int i = 0; i < PER_THREAD; i++) {
                wrong.inc();
            }
        });
        System.out.println("5: galat lock -> got " + wrong.count + " (expected " + EXPECTED + ")");

        // 6. Rate limiter: 20 log ek saath, limit 3
        BadLimiter bad = new BadLimiter();
        System.out.println("6: bad limiter allowed = " + countAllowed(bad::allow, 20) + " (limit " + LIMIT + ")");

        SyncLimiter syncLimiter = new SyncLimiter();
        System.out.println("6: synchronized limiter allowed = " + countAllowed(syncLimiter::allow, 20));

        AtomicLimiter atomicLimiter = new AtomicLimiter();
        System.out.println("6: atomic limiter allowed = " + countAllowed(atomicLimiter::allow, 20));
    }
}