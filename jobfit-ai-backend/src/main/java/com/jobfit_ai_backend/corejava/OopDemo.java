package com.jobfit_ai_backend.corejava;

import com.jobfit_ai_backend.corejava.model.JobDescription;
import com.jobfit_ai_backend.corejava.model.Resume;
import com.jobfit_ai_backend.corejava.model.Skill;
import com.jobfit_ai_backend.corejava.util.SkillMatcher;

public class OopDemo {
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

        JobDescription jd2 = new JobDescription("Backend Intern");

        System.out.println(resume);
        System.out.println(jd);
        System.out.println(jd2);

        System.out.println("Matched: " + SkillMatcher.countMatched(resume, jd));
        System.out.println("Match %: " + SkillMatcher.matchPercentage(resume, jd));

        // Edge case 1: level 0
        try {
            new Skill("java", 0);
        } catch (IllegalArgumentException e) {
            System.out.println("Edge 1: " + e.getMessage());
        }

        // Edge case 2: sirf spaces wala naam
        try {
            new Resume("  ");
        } catch (IllegalArgumentException e) {
            System.out.println("Edge 2: " + e.getMessage());
        }

        // Edge case 3: 0 skills wali JD
        Resume r = new Resume("Monaz");
        r.addSkill(new Skill("java", 4));
        System.out.println("Edge 3: " + SkillMatcher.matchPercentage(r, jd2));

        // Bug test
        JobDescription jd3 = new JobDescription("Test Role");
        jd3.addRequiredSkill("java");
        jd3.addRequiredSkill("docker");
        jd3.addRequiredSkill("kafka");
        System.out.println("Bug test: " + SkillMatcher.matchPercentage(r, jd3));
    }
}