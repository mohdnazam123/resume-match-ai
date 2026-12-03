package com.jobfit_ai_backend.corejava;

import com.jobfit_ai_backend.corejava.parser.ResumeParserFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class ExecutorDemo {

    static void sleepQuietly(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    static void stop(ExecutorService pool) throws InterruptedException {
        pool.shutdown();
        if (!pool.awaitTermination(3, TimeUnit.SECONDS)) {
            pool.shutdownNow();
        }
    }

    static ThreadFactory namedFactory(String prefix) {
        AtomicInteger counter = new AtomicInteger(1);
        return r -> new Thread(r, prefix + "-" + counter.getAndIncrement());
    }

    public static void main(String[] args) throws Exception {

        // 1. Thread reuse: 5 kaam, sirf 2 threads
        ExecutorService pool = Executors.newFixedThreadPool(2, namedFactory("parser"));
        Set<String> names = ConcurrentHashMap.newKeySet();
        for (int i = 0; i < 5; i++) {
            pool.submit(() -> {
                names.add(Thread.currentThread().getName());
                sleepQuietly(50);
            });
        }
        stop(pool);
        System.out.println("1: 5 tasks, threads = " + new TreeSet<>(names));

        // 2. Callable: value lautata hai
        ExecutorService pool2 = Executors.newFixedThreadPool(2);
        Future<Integer> answer = pool2.submit(() -> 21 * 2);
        System.out.println("2: " + answer.get());

        // 3. invokeAll: 3 resume parallel parse, jawab submit ke order mein
        List<Callable<String>> jobs = new ArrayList<>();
        for (String file : new String[]{"monaz.pdf", "ali.docx", "notes.xyz"}) {
            jobs.add(() -> ResumeParserFactory.getParser(file).parse(file));
        }
        List<Future<String>> results = pool2.invokeAll(jobs);
        for (Future<String> result : results) {
            try {
                System.out.println("3: " + result.get());
            } catch (ExecutionException e) {
                System.out.println("3: ExecutionException -> cause "
                        + e.getCause().getClass().getSimpleName() + ": " + e.getCause().getMessage());
            }
        }

        // 4. Sequential vs pool
        int n = 4;
        Runnable slow = () -> sleepQuietly(200);

        long seqStart = System.currentTimeMillis();
        for (int i = 0; i < n; i++) {
            slow.run();
        }
        long seq = System.currentTimeMillis() - seqStart;

        ExecutorService pool4 = Executors.newFixedThreadPool(n);
        long parStart = System.currentTimeMillis();
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            futures.add(pool4.submit(slow));
        }
        for (Future<?> f : futures) {
            f.get();
        }
        long par = System.currentTimeMillis() - parStart;
        stop(pool4);
        System.out.println("4: pool tez nikla -> " + (par < seq));

        // 5. Bounded pool: 1 thread + queue mein 1 jagah, teesra reject
        ThreadPoolExecutor small = new ThreadPoolExecutor(
                1, 1, 0L, TimeUnit.MILLISECONDS, new ArrayBlockingQueue<>(1));
        Runnable longTask = () -> sleepQuietly(300);
        small.submit(longTask);
        small.submit(longTask);
        try {
            small.submit(longTask);
            System.out.println("5: teesra task bhi chal gaya");
        } catch (RejectedExecutionException e) {
            System.out.println("5: RejectedExecutionException (1 chal raha, 1 queue mein, teesre ki jagah nahi)");
        }
        stop(small);

        // 6. Timeout aur cancel
        Future<String> slowJob = pool2.submit(() -> {
            Thread.sleep(500);
            return "done";
        });
        try {
            slowJob.get(100, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            System.out.println("6: TimeoutException (100 ms mein jawab nahi aaya)");
            slowJob.cancel(true);
            System.out.println("6: cancel ke baad isCancelled = " + slowJob.isCancelled());
        }

        // 7. submit exception chhupa leta hai jab tak get() na bulao
        Runnable broken = () -> {
            throw new IllegalStateException("kuch toota");
        };
        Future<?> silent = pool2.submit(broken);
        sleepQuietly(100);
        System.out.println("7: task fail hua par abhi tak koi error nahi dikha");
        try {
            silent.get();
        } catch (ExecutionException e) {
            System.out.println("7: future.get() se pata chala -> "
                    + e.getCause().getClass().getSimpleName() + ": " + e.getCause().getMessage());
        }

        stop(pool2);
    }
}