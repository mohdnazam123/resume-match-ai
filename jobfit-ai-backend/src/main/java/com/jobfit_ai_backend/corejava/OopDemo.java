package com.jobfit_ai_backend.corejava;

import com.jobfit_ai_backend.corejava.model.JobDescription;
import com.jobfit_ai_backend.corejava.model.Resume;
import com.jobfit_ai_backend.corejava.model.Skill;
import com.jobfit_ai_backend.corejava.util.SkillMatcher;

public class OopDemo {
    public static void main(String[] args) {
        // Week 3 Din 1: inheritance (BaseEntity)
        Resume a = new Resume("Monaz");
        Resume b = new Resume("Ali");
        JobDescription j = new JobDescription("Dev", "TCS");

        System.out.println("a id: " + a.getId());
        System.out.println("b id: " + b.getId());
        System.out.println("j id: " + j.getId());
        System.out.println("j created: " + j.getCreatedAt());
        System.out.println();

        // Purana code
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

        JobDescription jd3 = new JobDescription("Test Role");
        jd3.addRequiredSkill("java");
        jd3.addRequiredSkill("docker");
        jd3.addRequiredSkill("kafka");
        System.out.println("Bug test: " + SkillMatcher.matchPercentage(resume, jd3));
    }
}