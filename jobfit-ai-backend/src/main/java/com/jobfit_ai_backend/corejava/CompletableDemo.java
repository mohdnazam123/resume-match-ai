package com.jobfit_ai_backend.corejava;

import com.jobfit_ai_backend.corejava.parser.ResumeParserFactory;
import com.jobfit_ai_backend.corejava.util.TextCleaner;

import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class CompletableDemo {

    static void pause(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    static String parse(String file) {
        pause(300);
        return ResumeParserFactory.getParser(file).parse(file);
    }

    static String cleanJd(String jd) {
        pause(300);
        return TextCleaner.clean(jd);
    }

    static String callAi(String text, long ms) {
        pause(ms);
        return "AI score 72 for [" + text + "]";
    }

    // CompletionException / ExecutionException ke andar ki asli wajah nikalta hai
    static Throwable unwrap(Throwable t) {
        while ((t instanceof CompletionException || t instanceof ExecutionException) && t.getCause() != null) {
            t = t.getCause();
        }
        return t;
    }

    public static void main(String[] args) throws Exception {

        AtomicInteger counter = new AtomicInteger(1);
        ExecutorService pool = Executors.newFixedThreadPool(4,
                r -> new Thread(r, "cf-" + counter.getAndIncrement()));

        // 1. supplyAsync: kaam pool ke thread par chala
        CompletableFuture<String> first = CompletableFuture.supplyAsync(
                () -> Thread.currentThread().getName(), pool);
        System.out.println("1: kaam chala thread par -> " + first.join());

        // 2. thenApply chain aur thenAccept
        String chain = CompletableFuture.supplyAsync(() -> "  Java, Spring  ", pool)
                .thenApply(TextCleaner::clean)
                .thenApply(String::toUpperCase)
                .join();
        System.out.println("2: " + chain);
        CompletableFuture.supplyAsync(() -> "java", pool)
                .thenAccept(s -> System.out.println("2: thenAccept ne mila -> " + s))
                .join();

        // 3. thenCombine: resume parse aur JD saaf, parallel
        String jd = "We need Java, Spring-Boot & Docker!!";

        long seqStart = System.currentTimeMillis();
        String seqResume = parse("monaz.pdf");
        String seqJd = cleanJd(jd);
        String seqResult = seqResume + " | " + seqJd;
        long seq = System.currentTimeMillis() - seqStart;

        long parStart = System.currentTimeMillis();
        CompletableFuture<String> resumeFuture = CompletableFuture.supplyAsync(() -> parse("monaz.pdf"), pool);
        CompletableFuture<String> jdFuture = CompletableFuture.supplyAsync(() -> cleanJd(jd), pool);
        String combined = resumeFuture.thenCombine(jdFuture, (res, cleaned) -> res + " | " + cleaned).join();
        long par = System.currentTimeMillis() - parStart;

        System.out.println("3: " + combined);
        System.out.println("3: parallel tez nikla -> " + (par < seq)
                + ", result same -> " + combined.equals(seqResult));

        // 4. thenCompose: agla kaam pichhle ke result par depend karta hai
        String composed = CompletableFuture.supplyAsync(() -> parse("ali.docx"), pool)
                .thenCompose(text -> CompletableFuture.supplyAsync(() -> callAi(text, 100), pool))
                .join();
        System.out.println("4: " + composed);

        // 5. allOf: 3 files parallel, sab ka intezaar
        List<String> files = List.of("a.pdf", "b.docx", "c.pdf");
        List<CompletableFuture<String>> futures = files.stream()
                .map(file -> CompletableFuture.supplyAsync(() -> parse(file), pool))
                .toList();
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        List<String> all = futures.stream().map(CompletableFuture::join).toList();
        System.out.println("5: " + all);

        // 6. exceptionally: error aaye toh fallback
        String safe = CompletableFuture.supplyAsync(() -> parse("notes.xyz"), pool)
                .exceptionally(ex -> "FALLBACK: " + unwrap(ex).getClass().getSimpleName())
                .join();
        System.out.println("6: " + safe);

        // 7. handle: success aur error dono
        for (String file : new String[]{"monaz.pdf", "notes.xyz"}) {
            String out = CompletableFuture.supplyAsync(() -> parse(file), pool)
                    .handle((res, ex) -> ex == null ? "OK -> " + res : "FAIL -> " + unwrap(ex).getMessage())
                    .join();
            System.out.println("7: " + out);
        }

        // 8. join aur get ka fark
        CompletableFuture<String> failing = CompletableFuture.supplyAsync(() -> parse("notes.xyz"), pool);
        try {
            failing.join();
        } catch (CompletionException e) {
            System.out.println("8: join -> CompletionException, cause = " + e.getCause().getClass().getSimpleName());
        }
        try {
            failing.get();
        } catch (ExecutionException e) {
            System.out.println("8: get -> ExecutionException, cause = " + e.getCause().getClass().getSimpleName());
        }

        // 9. orTimeout: AI 600 ms leta hai, hum 100 ms se zyada nahi ruk sakte
        String aiResult = CompletableFuture.supplyAsync(() -> callAi("resume", 600), pool)
                .orTimeout(100, TimeUnit.MILLISECONDS)
                .exceptionally(ex -> "AI timeout, fallback score 50 (" + unwrap(ex).getClass().getSimpleName() + ")")
                .join();
        System.out.println("9: " + aiResult);

        // 10. completeOnTimeout: timeout par seedha default value
        String defaulted = CompletableFuture.supplyAsync(() -> callAi("resume", 600), pool)
                .completeOnTimeout("default score 50", 100, TimeUnit.MILLISECONDS)
                .join();
        System.out.println("10: " + defaulted);

        // 11. Error chup-chaap: join/get na bulao toh pata hi nahi chalta
        CompletableFuture<Void> silent = CompletableFuture.runAsync(() -> {
            throw new IllegalStateException("kuch toota");
        }, pool);
        pause(100);
        System.out.println("11: task fail hua par koi error nahi dikha, isCompletedExceptionally = "
                + silent.isCompletedExceptionally());

        pool.shutdown();
        if (!pool.awaitTermination(3, TimeUnit.SECONDS)) {
            pool.shutdownNow();
        }
    }
}