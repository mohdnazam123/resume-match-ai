package com.jobfit_ai_backend.corejava;

import com.jobfit_ai_backend.corejava.model.Resume;
import com.jobfit_ai_backend.corejava.model.Skill;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class StreamBugDemo {

    // BUG 1: Optional.get() bina check
    static String levelBad(Resume r, String name) {
        return String.valueOf(r.findSkill(name).get().getLevel());
    }

    static String levelGood(Resume r, String name) {
        return r.findSkill(name)
                .map(s -> String.valueOf(s.getLevel()))
                .orElse("nahi hai");
    }

    public static void main(String[] args) {

        Resume r = new Resume("Monaz");
        r.addSkill(new Skill("java", 4));

        // 1. get() bina check
        System.out.println("1: good -> " + levelGood(r, "java") + ", " + levelGood(r, "docker"));
        try {
            levelBad(r, "docker");
        } catch (NoSuchElementException e) {
            System.out.println("1: bad -> NoSuchElementException");
        }

        // 2. toMap mein duplicate key
        List<Skill> dup = List.of(new Skill("java", 4), new Skill("spring", 3), new Skill("java", 2));
        try {
            dup.stream().collect(Collectors.toMap(Skill::getName, Skill::getLevel));
        } catch (IllegalStateException e) {
            System.out.println("2: bad -> IllegalStateException (duplicate key)");
        }
        Map<String, Integer> best = dup.stream()
                .collect(Collectors.toMap(Skill::getName, Skill::getLevel, Math::max, LinkedHashMap::new));
        System.out.println("2: fix -> " + best);

        // 3. sorted() aise type par jo Comparable nahi
        try {
            Stream.of(new Object(), new Object()).sorted().toList();
        } catch (ClassCastException e) {
            System.out.println("3: bad -> ClassCastException (Object Comparable nahi)");
        }
        long count = Stream.of(new Object(), new Object())
                .sorted(Comparator.comparingInt(Object::hashCode))
                .count();
        System.out.println("3: fix (Comparator ke saath) -> " + count + " elements");

        // 4. Integer ko == se compare karna
        Integer a = 127, b = 127, c = 1000, d = 1000;
        System.out.println("4: 127 == 127 -> " + (a == b));
        System.out.println("4: 1000 == 1000 -> " + (c == d) + " (bug)");
        System.out.println("4: 1000 equals 1000 -> " + c.equals(d));
    }
}