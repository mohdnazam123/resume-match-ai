package com.jobfit_ai_backend.corejava.util;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public class KeywordFrequency {

    // Har keyword kitni baar aaya
    public static Map<String, Integer> count(String[] keywords) {
        Map<String, Integer> freq = new LinkedHashMap<>();
        if (keywords == null) {
            return freq;
        }
        for (String keyword : keywords) {
            if (keyword == null) {
                continue;
            }
            freq.put(keyword, freq.getOrDefault(keyword, 0) + 1);
        }

        return freq;
    }
    public static Set<String> atLeast(Map<String, Integer> freq, int minCount) {
        Set<String> result = new LinkedHashSet<>();
        if (freq == null) {
            return result;
        }
        for (Map.Entry<String, Integer> entry : freq.entrySet()) {
            if (entry.getValue() >= minCount) {
                result.add(entry.getKey());
            }
        }
        return result;
    }

    // Sabse zyada aane wale n keywords (abhi simple loop se, Din 5 mein sort se karenge)
    public static Map<String, Integer> top(Map<String, Integer> freq, int n) {
        Map<String, Integer> copy = new LinkedHashMap<>(freq);
        Map<String, Integer> result = new LinkedHashMap<>();

        while (result.size() < n && !copy.isEmpty()) {
            String bestKey = null;
            int bestCount = -1;
            for (Map.Entry<String, Integer> entry : copy.entrySet()) {
                if (entry.getValue() > bestCount) {
                    bestKey = entry.getKey();
                    bestCount = entry.getValue();
                }
            }
            result.put(bestKey, bestCount);
            copy.remove(bestKey);
        }
        return result;
    }

    // JD ke keywords ko unki ginti se tolke score: jo keyword zyada aaya uski value zyada
    public static double weightedMatch(Map<String, Integer> jdFreq, Set<String> resumeKeywords) {
        if (jdFreq == null || resumeKeywords == null) {
            return 0.0;
        }
        int total = 0;
        int matched = 0;
        for (Map.Entry<String, Integer> entry : jdFreq.entrySet()) {
            total += entry.getValue();
            if (resumeKeywords.contains(entry.getKey())) {
                matched += entry.getValue();
            }
        }

        if (total == 0) {
            return 0.0;
        }
        return matched * 100.0 / total;
    }
}