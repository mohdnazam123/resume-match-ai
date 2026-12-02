package com.jobfit_ai_backend.corejava;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CollectionBugDemo {

    // BUG 1: get() na mile toh null deta hai, null + 1 se crash
    static Map<String, Integer> countBad(String[] words) {
        Map<String, Integer> freq = new LinkedHashMap<>();
        for (String w : words) {
            freq.put(w, freq.get(w) + 1);
        }
        return freq;
    }

    static Map<String, Integer> countGood(String[] words) {
        Map<String, Integer> freq = new LinkedHashMap<>();
        for (String w : words) {
            freq.put(w, freq.getOrDefault(w, 0) + 1);
        }
        return freq;
    }

    public static void main(String[] args) {
        String[] words = { "java", "spring", "java" };

        try {
            countBad(words);
        } catch (NullPointerException e) {
            System.out.println("1: NullPointerException (get ne null diya)");
        }
        System.out.println("1: fix -> " + countGood(words));

        // BUG 2: loop mein remove, kabhi exception nahi aata par element chhoot jata hai
        List<String> list = new ArrayList<>(List.of("java", "spring", "docker"));
        List<String> visited = new ArrayList<>();
        for (String s : list) {
            visited.add(s);
            if (s.equals("spring")) {
                list.remove(s);
            }
        }
        System.out.println("2: visited " + visited + " list " + list + " (docker dekha hi nahi, aur koi error nahi)");

        // BUG 3: Arrays.asList fixed-size hai
        List<String> fixed = Arrays.asList("java", "spring");
        fixed.set(0, "kotlin");
        try {
            fixed.add("docker");
        } catch (UnsupportedOperationException e) {
            System.out.println("3: add nahi hota, sirf set hota hai " + fixed);
        }
        List<String> fixedGood = new ArrayList<>(Arrays.asList("java", "spring"));
        fixedGood.add("docker");
        System.out.println("3: fix -> " + fixedGood);

        // BUG 4: remove(int index) vs remove(Object)
        List<Integer> nums = new ArrayList<>(List.of(10, 20, 30));
        nums.remove(1);
        System.out.println("4: remove(1) index hatata hai -> " + nums);
        nums.remove(Integer.valueOf(10));
        System.out.println("4: remove(Integer.valueOf(10)) value hatata hai -> " + nums);
    }
}