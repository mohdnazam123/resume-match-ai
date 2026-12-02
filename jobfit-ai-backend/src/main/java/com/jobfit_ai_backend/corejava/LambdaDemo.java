package com.jobfit_ai_backend.corejava;

import com.jobfit_ai_backend.corejava.model.JobDescription;
import com.jobfit_ai_backend.corejava.model.Resume;
import com.jobfit_ai_backend.corejava.model.Skill;
import com.jobfit_ai_backend.corejava.scoring.ScoreCalculator;
import com.jobfit_ai_backend.corejava.scoring.ScoringRule;
import com.jobfit_ai_backend.corejava.util.SkillGapAnalyzer;

import java.util.*;
import java.util.function.*;

public class LambdaDemo {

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

        // 1. Comparator ab ek line mein (Din 5 ke 8 line ke anonymous class ki jagah)
        List<Skill> skills = new ArrayList<>(List.of(
                new Skill("spring", 3), new Skill("java", 4),
                new Skill("mysql", 3), new Skill("docker", 2)));
        skills.sort((a, b) -> Integer.compare(b.getLevel(), a.getLevel()));
        System.out.println("1: " + show(skills));

        // 2. Method reference + Comparator.comparing
        skills.sort(Comparator.comparing(Skill::getName));
        System.out.println("2: " + show(skills));

        // 3. Predicate: haan/na, aur jod-tod
        Predicate<Skill> strong = s -> s.getLevel() >= 3;
        Predicate<Skill> startsWithS = s -> s.getName().startsWith("s");
        System.out.println("3: " + strong.test(new Skill("java", 4))
                + " " + strong.test(new Skill("docker", 2))
                + " " + strong.and(startsWithS).test(new Skill("spring", 3))
                + " " + strong.negate().test(new Skill("docker", 2)));

        // 4. Function: ek type se doosra, aur jodna
        Function<Skill, String> toName = Skill::getName;
        Function<String, String> upper = String::toUpperCase;
        Function<String, Integer> len = String::length;
        System.out.println("4: " + toName.andThen(upper).apply(new Skill("java", 4))
                + " " + len.apply("spring"));

        // 5. Consumer aur Supplier
        Consumer<String> printer = s -> System.out.println("5: skill -> " + s);
        printer.accept("java");
        Supplier<String> defaultSkill = () -> "unknown";
        System.out.println("5: " + defaultSkill.get());

        // 6. BiFunction: do input
        BiFunction<Integer, Integer, Double> percent =
                (part, total) -> total == 0 ? 0.0 : part * 100.0 / total;
        System.out.println("6: " + percent.apply(2, 4) + " " + percent.apply(1, 3) + " " + percent.apply(1, 0));

        // 7. Collection ke apne lambda methods
        List<String> names = new ArrayList<>(List.of("java", "spring", "docker", "kafka", "mysql"));
        names.removeIf(n -> n.length() > 5);
        names.replaceAll(String::toUpperCase);
        System.out.println("7: " + names);

        // 8. Map.merge: counting ek line mein (Din 4 ka getOrDefault wala kaam)
        Map<String, Integer> freq = new LinkedHashMap<>();
        for (String w : new String[]{"java", "spring", "java"}) {
            freq.merge(w, 1, Integer::sum);
        }
        System.out.println("8: " + freq);

        // 9. Lambda bahar ke variable ko dekh sakta hai, par wo effectively final hona chahiye
        int minLevel = 3;
        Predicate<Skill> atLeastMin = s -> s.getLevel() >= minLevel;
        System.out.println("9: " + atLeastMin.test(new Skill("mysql", 3)));

        // 10. Apna functional interface: ScoringRule
        Resume resume = new Resume("Monaz");
        resume.addSkill(new Skill("java", 4));
        resume.addSkill(new Skill("spring", 3));
        resume.addSkill(new Skill("mysql", 3));

        JobDescription jd = new JobDescription("Java Developer", "TCS");
        jd.addRequiredSkill("Java");
        jd.addRequiredSkill("Spring");
        jd.addRequiredSkill("Docker");
        jd.addRequiredSkill("Kafka");

        ScoringRule skillMatch = SkillGapAnalyzer::matchPercentage;
        ScoringRule titleFit = (r, j) ->
                j.getTitle().toLowerCase().contains("java") && r.hasSkill("java") ? 100.0 : 0.0;
        ScoringRule experience = (r, j) -> Math.min(r.getSkillCount() * 20.0, 100.0);

        System.out.println("10: skillMatch alone = " + skillMatch.apply(resume, jd));

        ScoreCalculator calc = new ScoreCalculator();
        calc.addRule(skillMatch, 0.5);
        calc.addRule(titleFit, 0.25);
        calc.addRule(experience, 0.25);
        System.out.println("10: total = " + calc.calculate(resume, jd));

        // 11. Galat rule/weight
        try {
            calc.addRule(null, 0.5);
        } catch (IllegalArgumentException e) {
            System.out.println("11: " + e.getMessage());
        }
        try {
            calc.addRule(skillMatch, 0);
        } catch (IllegalArgumentException e) {
            System.out.println("11: " + e.getMessage());
        }
    }
}