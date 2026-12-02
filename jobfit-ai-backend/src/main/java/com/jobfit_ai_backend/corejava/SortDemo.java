package com.jobfit_ai_backend.corejava;

import com.jobfit_ai_backend.corejava.model.Resume;
import com.jobfit_ai_backend.corejava.model.Skill;
import com.jobfit_ai_backend.corejava.util.KeywordExtractor;
import com.jobfit_ai_backend.corejava.util.KeywordFrequency;
import com.jobfit_ai_backend.corejava.util.SkillComparators;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public class SortDemo {

    static String show(List<Skill> skills) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < skills.size(); i++) {
            sb.append(skills.get(i).getName()).append("(").append(skills.get(i).getLevel()).append(")");
            if (i < skills.size() - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }

    public static void main(String[] args) {

        Resume resume = new Resume("Monaz");
        resume.addSkill(new Skill("spring", 3));
        resume.addSkill(new Skill("java", 4));
        resume.addSkill(new Skill("mysql", 3));
        resume.addSkill(new Skill("docker", 2));
        resume.addSkill(new Skill("kafka", 1));

        // 1. Comparable: natural order (naam A-Z)
        List<Skill> byName = new ArrayList<>(resume.getSkills());
        Collections.sort(byName);
        System.out.println("1: " + show(byName));

        // 2. Comparator: level zyada pehle
        List<Skill> desc = new ArrayList<>(resume.getSkills());
        desc.sort(SkillComparators.BY_LEVEL_DESC);
        System.out.println("2: " + show(desc));

        // 3. Comparator: level kam pehle
        List<Skill> asc = new ArrayList<>(resume.getSkills());
        asc.sort(SkillComparators.BY_LEVEL_ASC);
        System.out.println("3: " + show(asc));

        // 4. Read-only list ko seedha sort nahi kar sakte
        try {
            resume.getSkills().sort(SkillComparators.BY_LEVEL_DESC);
        } catch (UnsupportedOperationException e) {
            System.out.println("4: original list sort nahi hoti (read-only)");
        }

        // 5. Loop mein remove: ConcurrentModificationException
        List<String> names = new ArrayList<>(List.of("java", "spring", "docker", "kafka", "mysql"));
        try {
            for (String n : names) {
                if (n.equals("spring")) {
                    names.remove(n);
                }
            }
        } catch (java.util.ConcurrentModificationException e) {
            System.out.println("5: ConcurrentModificationException aaya");
        }

        // 6. Iterator.remove: safe tareeka
        List<String> names2 = new ArrayList<>(List.of("java", "spring", "docker", "kafka", "mysql"));
        Iterator<String> it = names2.iterator();
        while (it.hasNext()) {
            if (it.next().length() > 5) {
                it.remove();
            }
        }
        System.out.println("6: " + names2);

        // 7. removeIf: chhota tareeka (lambda Week 6 mein detail se aayega)
        List<String> names3 = new ArrayList<>(List.of("java", "spring", "docker", "kafka", "mysql"));
        names3.removeIf(n -> n.startsWith("k"));
        System.out.println("7: " + names3);

        // 8. Naya top()
        String jdText = "We need a Java developer. Java and Spring Boot experience. "
                + "Spring Boot REST APIs with Java, MySQL and Docker.";
        Map<String, Integer> freq = KeywordFrequency.count(KeywordExtractor.extract(jdText));
        System.out.println("8: top3 " + KeywordFrequency.top(freq, 3));
        System.out.println("8: top5 " + KeywordFrequency.top(freq, 5));

        // 9. TreeSet<Skill>: compareTo se sorted aur duplicate bhi hat jata hai
        Set<Skill> tree = new TreeSet<>();
        tree.add(new Skill("java", 4));
        tree.add(new Skill("docker", 2));
        tree.add(new Skill("java", 2));
        System.out.println("9: " + show(new ArrayList<>(tree)));
    }
}