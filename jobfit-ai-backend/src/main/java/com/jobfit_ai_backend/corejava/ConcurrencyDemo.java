package com.jobfit_ai_backend.corejava;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

public class ConcurrencyDemo {

    static final int THREADS = 50;
    static final int PER_THREAD = 10_000;
    static final int EXPECTED = THREADS * PER_THREAD;
    static final String[] KEYS = {"java", "spring", "docker"};

    static void pause(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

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

    static int sum(Map<String, Integer> map) {
        int total = 0;
        for (int v : map.values()) {
            total += v;
        }
        return total;
    }

    static class PlainFlag {
        boolean running = true;
        long spins;
    }

    static class VolatileFlag {
        volatile boolean running = true;
        long spins;
    }

    static class VolatileCounter {
        volatile int count;
        void inc() {
            count++;
        }
    }

    static boolean plainWorkerStops() throws Exception {
        PlainFlag flag = new PlainFlag();
        Thread t = new Thread(() -> {
            long deadline = System.nanoTime() + 3_000_000_000L;
            while (flag.running && System.nanoTime() < deadline) {
                flag.spins++;
            }
        }, "plain-worker");
        t.setDaemon(true);
        t.start();
        pause(100);
        flag.running = false;
        t.join(500);
        return !t.isAlive();
    }

    static boolean volatileWorkerStops() throws Exception {
        VolatileFlag flag = new VolatileFlag();
        Thread t = new Thread(() -> {
            long deadline = System.nanoTime() + 3_000_000_000L;
            while (flag.running && System.nanoTime() < deadline) {
                flag.spins++;
            }
        }, "volatile-worker");
        t.setDaemon(true);
        t.start();
        pause(100);
        flag.running = false;
        t.join(500);
        return !t.isAlive();
    }

    static void lockBoth(ReentrantLock first, ReentrantLock second, AtomicInteger gaveUp) {
        first.lock();
        try {
            pause(100);
            boolean got = false;
            try {
                got = second.tryLock(200, TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            if (got) {
                second.unlock();
            } else {
                gaveUp.incrementAndGet();
            }
        } finally {
            first.unlock();
        }
    }

    public static void main(String[] args) throws Exception {

        // 1. Plain HashMap: get + put
        Map<String, Integer> plain = new HashMap<>();
        for (String k : KEYS) {
            plain.put(k, 0);
        }
        runConcurrently(THREADS, () -> {
            for (int i = 0; i < PER_THREAD; i++) {
                String k = KEYS[i % KEYS.length];
                plain.put(k, plain.get(k) + 1);
            }
        });
        System.out.println("1: HashMap get+put -> got " + sum(plain) + " (expected " + EXPECTED + ")");

        // 2. ConcurrentHashMap par bhi get + put galat
        Map<String, Integer> chm1 = new ConcurrentHashMap<>();
        for (String k : KEYS) {
            chm1.put(k, 0);
        }
        runConcurrently(THREADS, () -> {
            for (int i = 0; i < PER_THREAD; i++) {
                String k = KEYS[i % KEYS.length];
                chm1.put(k, chm1.get(k) + 1);
            }
        });
        System.out.println("2: ConcurrentHashMap get+put -> got " + sum(chm1) + " (expected " + EXPECTED + ")");

        // 3. merge atomic hai
        Map<String, Integer> chm2 = new ConcurrentHashMap<>();
        runConcurrently(THREADS, () -> {
            for (int i = 0; i < PER_THREAD; i++) {
                chm2.merge(KEYS[i % KEYS.length], 1, Integer::sum);
            }
        });
        System.out.println("3: ConcurrentHashMap merge -> " + sum(chm2));

        // 4. Cache stampede: 20 threads, same JD, AI call kitni baar
        AtomicInteger badLoads = new AtomicInteger();
        Map<String, String> badCache = new ConcurrentHashMap<>();
        runConcurrently(20, () -> {
            String v = badCache.get("jd-1");
            if (v == null) {
                badLoads.incrementAndGet();
                pause(50);
                badCache.put("jd-1", "ai-result");
            }
        });
        System.out.println("4: bad cache loads = " + badLoads.get() + " (1 hona chahiye)");

        AtomicInteger goodLoads = new AtomicInteger();
        Map<String, String> goodCache = new ConcurrentHashMap<>();
        runConcurrently(20, () -> goodCache.computeIfAbsent("jd-1", k -> {
            goodLoads.incrementAndGet();
            pause(50);
            return "ai-result";
        }));
        System.out.println("4: computeIfAbsent loads = " + goodLoads.get());

        // 5. Null: HashMap allow karta hai, ConcurrentHashMap nahi
        Map<String, Integer> hm = new HashMap<>();
        hm.put(null, 1);
        hm.put("a", null);
        System.out.println("5: HashMap null chalta hai -> " + hm);
        try {
            new ConcurrentHashMap<String, Integer>().put(null, 1);
        } catch (NullPointerException e) {
            System.out.println("5: ConcurrentHashMap null -> NullPointerException");
        }

        // 6. volatile flag
        System.out.println("6: plain flag -> worker ruka = " + plainWorkerStops() + " (aksar false)");
        System.out.println("6: volatile flag -> worker ruka = " + volatileWorkerStops());

        // 7. volatile atomicity nahi deta
        VolatileCounter vc = new VolatileCounter();
        runConcurrently(THREADS, () -> {
            for (int i = 0; i < PER_THREAD; i++) {
                vc.inc();
            }
        });
        System.out.println("7: volatile int count++ -> got " + vc.count + " (expected " + EXPECTED + ")");

        // 8. Deadlock banao aur pakdo
        Object lockA = new Object();
        Object lockB = new Object();
        Thread d1 = new Thread(() -> {
            synchronized (lockA) {
                pause(100);
                synchronized (lockB) {
                }
            }
        }, "dl-1");
        Thread d2 = new Thread(() -> {
            synchronized (lockB) {
                pause(100);
                synchronized (lockA) {
                }
            }
        }, "dl-2");
        d1.setDaemon(true);
        d2.setDaemon(true);
        d1.start();
        d2.start();
        pause(500);
        ThreadMXBean bean = ManagementFactory.getThreadMXBean();
        long[] stuck = bean.findDeadlockedThreads();
        System.out.println("8: deadlock mila -> " + (stuck == null ? 0 : stuck.length)
                + " threads, states: " + d1.getState() + " " + d2.getState());

        // 9. Fix: dono threads same order mein lock lein
        Object a2 = new Object();
        Object b2 = new Object();
        Runnable ordered = () -> {
            synchronized (a2) {
                pause(100);
                synchronized (b2) {
                }
            }
        };
        Thread f1 = new Thread(ordered, "ok-1");
        Thread f2 = new Thread(ordered, "ok-2");
        f1.setDaemon(true);
        f2.setDaemon(true);
        f1.start();
        f2.start();
        f1.join(2000);
        f2.join(2000);
        System.out.println("9: same lock order -> dono khatam = " + (!f1.isAlive() && !f2.isAlive()));

        // 10. Fix: tryLock with timeout
        ReentrantLock l1 = new ReentrantLock();
        ReentrantLock l2 = new ReentrantLock();
        AtomicInteger gaveUp = new AtomicInteger();
        Thread g1 = new Thread(() -> lockBoth(l1, l2, gaveUp), "try-1");
        Thread g2 = new Thread(() -> lockBoth(l2, l1, gaveUp), "try-2");
        g1.setDaemon(true);
        g2.setDaemon(true);
        g1.start();
        g2.start();
        g1.join(2000);
        g2.join(2000);
        System.out.println("10: tryLock -> dono khatam = " + (!g1.isAlive() && !g2.isAlive())
                + ", kisi ne haar maani = " + (gaveUp.get() >= 1));
    }
}