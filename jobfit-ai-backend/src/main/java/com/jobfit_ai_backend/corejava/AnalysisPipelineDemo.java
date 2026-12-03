package com.jobfit_ai_backend.corejava;

import com.jobfit_ai_backend.corejava.exception.InvalidResumeException;
import com.jobfit_ai_backend.corejava.util.KeywordExtractor;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class AnalysisPipelineDemo {

    static Set<String> keywordSet(String text) {
        return new LinkedHashSet<>(Arrays.asList(KeywordExtractor.extract(text)));
    }

    static CompletableFuture<Double> analyze(String resumeText, String jdText, ExecutorService pool) {

        CompletableFuture<Set<String>> resumeFuture = CompletableFuture.supplyAsync(() -> {
            if (resumeText == null || resumeText.isBlank()) {
                throw new InvalidResumeException("Resume ka text khali hai");
            }
            return keywordSet(resumeText);
        }, pool);

        CompletableFuture<Set<String>> jdFuture =
                CompletableFuture.supplyAsync(() -> keywordSet(jdText), pool);

        return resumeFuture
                .thenCombine(jdFuture, (resumeKeywords, jdKeywords) -> {
                    if (jdKeywords.isEmpty()) {
                        return 0.0;
                    }
                    Set<String> matched = new LinkedHashSet<>(jdKeywords);
                    matched.retainAll(resumeKeywords);
                    return matched.size() * 100.0 / jdKeywords.size();
                })
                .exceptionally(ex -> -1.0);
    }

    public static void main(String[] args) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);

        System.out.println("1: " + analyze("Java Spring MySQL", "Java Spring Docker Kafka", pool).join());
        System.out.println("2: " + analyze("", "Java Spring", pool).join());
        System.out.println("3: " + analyze(null, "Java Spring", pool).join());
        System.out.println("4: " + analyze("Java", "", pool).join());

        pool.shutdown();
        pool.awaitTermination(3, TimeUnit.SECONDS);
    }
}