package com.jobfit_ai_backend.corejava.util;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public class StreamKeywordFrequency {

    public static Map<String, Long> count(String[] keywords) {
        if (keywords == null) {
            return new LinkedHashMap<>();
        }
        return Arrays.stream(keywords)
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(Function.identity(), LinkedHashMap::new, Collectors.counting()));
    }

    public static Map<String, Long> top(Map<String, Long> freq, int n) {
        if (freq == null || n <= 0) {
            return new LinkedHashMap<>();
        }
        return freq.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(n)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
    }

    public static Set<String> atLeast(Map<String, Long> freq, long minCount) {
        if (freq == null) {
            return new LinkedHashSet<>();
        }
        return freq.entrySet().stream()
                .filter(e -> e.getValue() >= minCount)
                .map(Map.Entry::getKey)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}