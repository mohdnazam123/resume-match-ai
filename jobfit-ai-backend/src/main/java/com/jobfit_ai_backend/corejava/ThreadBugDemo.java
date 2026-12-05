package com.jobfit_ai_backend.corejava;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class ThreadBugDemo {

    static void pause(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws Exception {

        // BUG 1: join bhool gaye, result aane se pehle hi print kar diya
        AtomicInteger done = new AtomicInteger();
        Thread[] workers = new Thread[3];
        for (int i = 0; i < workers.length; i++) {
            workers[i] = new Thread(() -> {
                pause(100);
                done.incrementAndGet();
            });
            workers[i].start();
        }
        System.out.println("1: bad -> join ke bina done = " + done.get() + " (3 hona chahiye)");
        for (Thread w : workers) {
            w.join();
        }
        System.out.println("1: fix -> join ke baad done = " + done.get());

        // BUG 2: parallel stream mein shared ArrayList
        List<Integer> unsafe = new ArrayList<>();
        String outcome;
        try {
            IntStream.range(0, 100_000).parallel().forEach(unsafe::add);
            outcome = "size = " + unsafe.size();
        } catch (RuntimeException e) {
            outcome = e.getClass().getSimpleName();
        }
        System.out.println("2: bad -> " + outcome + " (100000 hona chahiye)");

        List<Integer> safe = IntStream.range(0, 100_000).parallel().boxed().collect(Collectors.toList());
        System.out.println("2: fix -> collect se size = " + safe.size());

        // BUG 3: ek hi thread wale pool mein kaam ke andar kaam, aur uska intezaar
        ExecutorService single = Executors.newFixedThreadPool(1);
        Future<String> outer = single.submit(() -> {
            Future<String> inner = single.submit(() -> "inner done");
            return inner.get(500, TimeUnit.MILLISECONDS);
        });
        try {
            outer.get();
        } catch (ExecutionException e) {
            System.out.println("3: bad -> " + e.getCause().getClass().getSimpleName()
                    + " (inner ko thread mila hi nahi)");
        }
        single.shutdown();

        ExecutorService outerPool = Executors.newFixedThreadPool(1);
        ExecutorService innerPool = Executors.newFixedThreadPool(1);
        Future<String> okOuter = outerPool.submit(() -> {
            Future<String> inner = innerPool.submit(() -> "inner done");
            return inner.get(500, TimeUnit.MILLISECONDS);
        });
        System.out.println("3: fix -> " + okOuter.get());
        outerPool.shutdown();
        innerPool.shutdown();
    }
}