package com.jobfit_ai_backend.corejava;

import com.jobfit_ai_backend.corejava.model.JobDescription;
import com.jobfit_ai_backend.corejava.model.Resume;
import com.jobfit_ai_backend.corejava.model.Skill;
import com.jobfit_ai_backend.corejava.util.SkillGapAnalyzer;
import com.jobfit_ai_backend.corejava.util.StreamSkillGap;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.ConcurrentModificationException;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class StreamDemo {
    public static void main(String[] args) {

        List<Skill> skills = List.of(
                new Skill("spring", 3), new Skill("java", 4),
                new Skill("mysql", 3), new Skill("docker", 2),
                new Skill("kafka", 1));

        // 1. filter + map + toList
        List<String> strong = skills.stream()
                .filter(s -> s.getLevel() >= 3)
                .map(Skill::getName)
                .toList();
        System.out.println("1: " + strong);

        // 2. sorted: level zyada pehle, barabar ho toh naam A-Z
        Comparator<Skill> byLevelThenName =
                Comparator.comparingInt(Skill::getLevel).reversed().thenComparing(Skill::getName);
        List<String> sorted = skills.stream()
                .sorted(byLevelThenName)
                .map(Skill::getName)
                .toList();
        System.out.println("2: " + sorted);

        // 3. limit: top 3
        List<String> top3 = skills.stream()
                .sorted(byLevelThenName)
                .limit(3)
                .map(Skill::getName)
                .toList();
        System.out.println("3: " + top3);

        // 4. distinct: duplicate hatao
        List<String> unique = Stream.of("java", "spring", "java", "docker", "spring")
                .distinct()
                .toList();
        System.out.println("4: " + unique);

        // 5. count
        long strongCount = skills.stream().filter(s -> s.getLevel() >= 3).count();
        System.out.println("5: " + strongCount);

        // 6. anyMatch, allMatch, noneMatch
        System.out.println("6: " + skills.stream().anyMatch(s -> s.getLevel() == 1)
                + " " + skills.stream().allMatch(s -> s.getLevel() >= 2)
                + " " + skills.stream().noneMatch(s -> s.getName().equals("python")));

        // 7. sum, average, max
        int sum = skills.stream().mapToInt(Skill::getLevel).sum();
        double avg = skills.stream().mapToInt(Skill::getLevel).average().orElse(0.0);
        int max = skills.stream().mapToInt(Skill::getLevel).max().orElse(0);
        System.out.println("7: sum=" + sum + " avg=" + avg + " max=" + max);

        // 8. joining
        String joined = skills.stream()
                .map(Skill::getName)
                .map(String::toUpperCase)
                .collect(Collectors.joining(", ", "[", "]"));
        System.out.println("8: " + joined);

        // 9. Stream ek hi baar chalti hai
        Stream<String> once = Stream.of("a", "b");
        once.forEach(x -> { });
        try {
            once.forEach(x -> { });
        } catch (IllegalStateException e) {
            System.out.println("9: IllegalStateException (stream ek hi baar chalti hai)");
        }

        // 10. Lazy: terminal step ke bina kuch nahi chalta
        List<String> log = new ArrayList<>();
        Stream<String> lazy = Stream.of("java", "spring", "docker")
                .filter(n -> {
                    log.add("filter " + n);
                    return n.length() > 4;
                });
        System.out.println("10: terminal se pehle log = " + log);
        List<String> res = lazy.toList();
        System.out.println("10: baad mein log = " + log + " result = " + res);

        // 11. Loop version vs Stream version
        Resume resume = new Resume("Monaz");
        resume.addSkill(new Skill("java", 4));
        resume.addSkill(new Skill("spring", 3));
        resume.addSkill(new Skill("mysql", 3));

        JobDescription jd = new JobDescription("Java Developer", "TCS");
        jd.addRequiredSkill("Java");
        jd.addRequiredSkill("Spring");
        jd.addRequiredSkill("Docker");
        jd.addRequiredSkill("Kafka");

        System.out.println("11: matched " + StreamSkillGap.matched(resume, jd));
        System.out.println("11: missing " + StreamSkillGap.missing(resume, jd));
        System.out.println("11: extra " + StreamSkillGap.extra(resume, jd));
        System.out.println("11: match % " + StreamSkillGap.matchPercentage(resume, jd));
        boolean same = SkillGapAnalyzer.matched(resume, jd).equals(StreamSkillGap.matched(resume, jd))
                && SkillGapAnalyzer.missing(resume, jd).equals(StreamSkillGap.missing(resume, jd));
        System.out.println("11: loop aur stream ka jawab same -> " + same);

        // 12. findFirst (Optional ka chhota sa nazara, detail Din 5 mein)
        String level4 = skills.stream().filter(s -> s.getLevel() == 4)
                .findFirst().map(Skill::getName).orElse("none");
        String level5 = skills.stream().filter(s -> s.getLevel() == 5)
                .findFirst().map(Skill::getName).orElse("none");
        System.out.println("12: " + level4 + " " + level5);

        // 13. Stream chalte waqt source badalna
        List<String> names = new ArrayList<>(List.of("java", "spring", "docker"));
        try {
            names.stream().forEach(n -> {
                if (n.equals("java")) {
                    names.add("kafka");
                }
            });
        } catch (ConcurrentModificationException e) {
            System.out.println("13: ConcurrentModificationException (stream chalte waqt source mat badlo)");
        }

        // 14. toList() ki list read-only hai
        try {
            skills.stream().map(Skill::getName).toList().add("x");
        } catch (UnsupportedOperationException e) {
            System.out.println("14: toList() ki list read-only hai");
        }
        List<String> editable = skills.stream().map(Skill::getName)
                .collect(Collectors.toCollection(ArrayList::new));
        editable.add("x");
        System.out.println("14: fix -> " + editable);

        System.out.println("15: " + StreamSkillGap.joinNames(skills, 3));
        System.out.println("15: " + StreamSkillGap.joinNames(skills, 1));
        System.out.println("15: '" + StreamSkillGap.joinNames(skills, 5) + "'");
        System.out.println("15: '" + StreamSkillGap.joinNames(null, 3) + "'");
    }
}