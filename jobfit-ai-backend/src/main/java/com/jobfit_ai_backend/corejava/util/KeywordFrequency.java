package com.jobfit_ai_backend.corejava.util;

import java.util.*;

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

    // Kam se kam minCount baar aane wale keywords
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

    // Sabse zyada aane wale n keywords (sort se)
    public static Map<String, Integer> top(Map<String, Integer> freq, int n) {
        Map<String, Integer> result = new LinkedHashMap<>();
        if (freq == null || n <= 0) {
            return result;
        }

        List<Map.Entry<String, Integer>> entries = new ArrayList<>(freq.entrySet());
        entries.sort(new Comparator<Map.Entry<String, Integer>>() {
            @Override
            public int compare(Map.Entry<String, Integer> a, Map.Entry<String, Integer> b) {
                return Integer.compare(b.getValue(), a.getValue());
            }
        });

        for (int i = 0; i < entries.size() && i < n; i++) {
            result.put(entries.get(i).getKey(), entries.get(i).getValue());
        }
        return result;
    }

    // JD ke keywords ko unki ginti se tolke score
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