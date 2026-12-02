package com.jobfit_ai_backend.corejava;

import com.jobfit_ai_backend.corejava.util.KeywordExtractor;
import com.jobfit_ai_backend.corejava.util.KeywordFrequency;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class MapDemo {
    public static void main(String[] args) {

        Map<String, Integer> levels = new LinkedHashMap<>();
        levels.put("java", 4);
        levels.put("spring", 3);
        Integer old = levels.put("java", 5);
        System.out.println("1: " + levels + " old=" + old);

        System.out.println("2: " + levels.get("java") + " " + levels.get("docker") + " "
                + levels.getOrDefault("docker", 0) + " " + levels.containsKey("spring"));

        for (Map.Entry<String, Integer> entry : levels.entrySet()) {
            System.out.println("3: " + entry.getKey() + " -> " + entry.getValue());
        }

        System.out.println("4: keys=" + levels.keySet() + " values=" + levels.values());

        Map<String, Integer> linked = new LinkedHashMap<>();
        Map<String, Integer> tree = new TreeMap<>();
        String[] names = { "spring", "java", "mysql" };
        for (String name : names) {
            linked.put(name, 1);
            tree.put(name, 1);
        }
        System.out.println("5: LinkedHashMap " + linked);
        System.out.println("5: TreeMap       " + tree);

        String jdText = "We need a Java developer. Java and Spring Boot experience. "
                + "Spring Boot REST APIs with Java, MySQL and Docker.";
        String resumeText = "Experienced in Java, Spring-Boot and MySQL";

        String[] jdKeywords = KeywordExtractor.extract(jdText);
        String[] resumeKeywords = KeywordExtractor.extract(resumeText);

        Map<String, Integer> freq = KeywordFrequency.count(jdKeywords);
        System.out.println("6: " + freq);
        System.out.println("7: top3 " + KeywordFrequency.top(freq, 3));

        Set<String> jdSet = new LinkedHashSet<>(freq.keySet());
        Set<String> resumeSet = new LinkedHashSet<>(Arrays.asList(resumeKeywords));

        Set<String> matched = new LinkedHashSet<>(jdSet);
        matched.retainAll(resumeSet);
        Set<String> missing = new LinkedHashSet<>(jdSet);
        missing.removeAll(resumeSet);

        System.out.println("8: matched " + matched);
        System.out.println("8: missing " + missing);

        double simple = matched.size() * 100.0 / jdSet.size();
        double weighted = KeywordFrequency.weightedMatch(freq, resumeSet);
        System.out.println("9: simple   " + String.format("%.1f", simple) + "%");
        System.out.println("9: weighted " + String.format("%.1f", weighted) + "%");

        System.out.println("10: atLeast 2 -> " + KeywordFrequency.atLeast(freq, 2));
        System.out.println("10: atLeast 3 -> " + KeywordFrequency.atLeast(freq, 3));
        System.out.println("10: atLeast 9 -> " + KeywordFrequency.atLeast(freq, 9));
        System.out.println("10: null map  -> " + KeywordFrequency.atLeast(null, 2));
    }
}