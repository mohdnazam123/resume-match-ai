package com.jobfit_ai_backend.corejava;

import com.jobfit_ai_backend.corejava.exception.InvalidResumeException;
import com.jobfit_ai_backend.corejava.model.JobDescription;
import com.jobfit_ai_backend.corejava.model.Resume;
import com.jobfit_ai_backend.corejava.model.Skill;
import com.jobfit_ai_backend.corejava.util.SkillMatcher;
import com.jobfit_ai_backend.corejava.util.StreamSkillMatcher;

import java.util.NoSuchElementException;
import java.util.Optional;

public class OptionalDemo {

    static String expensiveDefault() {
        System.out.println("   (expensiveDefault chala)");
        return "unknown";
    }

    public static void main(String[] args) {

        Resume resume = new Resume("Monaz");
        resume.addSkill(new Skill("java", 4));
        resume.addSkill(new Skill("spring", 3));
        resume.addSkill(new Skill("mysql", 3));

        JobDescription jd = new JobDescription("Java Developer", "TCS");
        jd.addRequiredSkill("Java");
        jd.addRequiredSkill("Spring");
        jd.addRequiredSkill("Docker");
        jd.addRequiredSkill("Kafka");

        // 1. findSkill: mili ya nahi
        Optional<Skill> found = resume.findSkill("Java");
        Optional<Skill> notFound = resume.findSkill("docker");
        System.out.println("1: " + found + " | " + notFound);

        // 2. isPresent / isEmpty
        System.out.println("2: " + found.isPresent() + " " + notFound.isEmpty());

        // 3. ifPresent / ifPresentOrElse
        found.ifPresent(s -> System.out.println("3: mila -> " + s.getName()));
        notFound.ifPresentOrElse(
                s -> System.out.println("3: mila -> " + s.getName()),
                () -> System.out.println("3: docker resume mein nahi hai"));

        // 4. map + orElse
        int level = found.map(Skill::getLevel).orElse(0);
        int missingLevel = notFound.map(Skill::getLevel).orElse(0);
        System.out.println("4: " + level + " " + missingLevel);

        // 5. orElse vs orElseGet
        System.out.println("5: orElse:");
        String a = Optional.of("java").orElse(expensiveDefault());
        System.out.println("5: orElseGet:");
        String b = Optional.of("java").orElseGet(() -> expensiveDefault());
        System.out.println("5: " + a + " " + b);

        // 6. orElseThrow
        try {
            notFound.orElseThrow(() -> new InvalidResumeException("Skill nahi mili: docker"));
        } catch (InvalidResumeException e) {
            System.out.println("6: " + e.getMessage());
        }

        // 7. filter
        System.out.println("7: " + found.filter(s -> s.getLevel() >= 4).isPresent()
                + " " + found.filter(s -> s.getLevel() >= 5).isPresent());

        // 8. of(null) vs ofNullable(null)
        try {
            Optional.of(null);
        } catch (NullPointerException e) {
            System.out.println("8: Optional.of(null) -> NullPointerException");
        }
        String maybeNull = null;
        System.out.println("8: ofNullable -> " + Optional.ofNullable(maybeNull));

        // 9. get() bina check
        try {
            notFound.get();
        } catch (NoSuchElementException e) {
            System.out.println("9: NoSuchElementException (get() bina check)");
        }

        // 10. chain: map + map + orElse
        String chain = resume.findSkill("spring")
                .map(Skill::getName)
                .map(String::toUpperCase)
                .orElse("NONE");
        System.out.println("10: " + chain);

        // 11. SkillMatcher: loop version vs stream version
        System.out.println("11: loop " + SkillMatcher.countMatched(resume, jd)
                + " stream " + StreamSkillMatcher.countMatched(resume, jd));
        System.out.println("11: loop " + SkillMatcher.matchPercentage(resume, jd)
                + " stream " + StreamSkillMatcher.matchPercentage(resume, jd));

        // 12. strongestMatchedSkill: kabhi mila, kabhi nahi
        System.out.println("12: " + StreamSkillMatcher.strongestMatchedSkill(resume, jd)
                .map(Skill::getName).orElse("koi match nahi"));

        JobDescription other = new JobDescription("Python Dev");
        other.addRequiredSkill("python");
        System.out.println("12: " + StreamSkillMatcher.strongestMatchedSkill(resume, other)
                .map(Skill::getName).orElse("koi match nahi"));
    }
}