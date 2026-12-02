package com.jobfit_ai_backend.corejava;

import com.jobfit_ai_backend.corejava.model.JobDescription;
import com.jobfit_ai_backend.corejava.model.Resume;
import com.jobfit_ai_backend.corejava.model.Skill;
import com.jobfit_ai_backend.corejava.util.SkillGapAnalyzer;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.TreeSet;

public class SetDemo {
    public static void main(String[] args) {

        Set<String> dup = new LinkedHashSet<>();
        System.out.println("1: " + dup.add("java") + " " + dup.add("spring") + " " + dup.add("java"));
        System.out.println("1: " + dup + " size=" + dup.size());

        Set<String> linked = new LinkedHashSet<>();
        linked.add("spring");
        linked.add("java");
        linked.add("mysql");
        System.out.println("2: LinkedHashSet " + linked);
        System.out.println("2: TreeSet       " + new TreeSet<>(linked));

        Set<String> a = new LinkedHashSet<>(Set.of("java"));
        a.add("spring");
        a.add("mysql");
        Set<String> b = new LinkedHashSet<>();
        b.add("java");
        b.add("spring");
        b.add("docker");
        b.add("kafka");

        Set<String> union = new LinkedHashSet<>(a);
        union.addAll(b);
        System.out.println("3: union        " + union);

        Set<String> inter = new LinkedHashSet<>(a);
        inter.retainAll(b);
        System.out.println("3: intersection " + inter);

        Set<String> aMinusB = new LinkedHashSet<>(a);
        aMinusB.removeAll(b);
        System.out.println("3: a - b        " + aMinusB);

        Set<String> bMinusA = new LinkedHashSet<>(b);
        bMinusA.removeAll(a);
        System.out.println("3: b - a        " + bMinusA);

        Set<String> copy = new LinkedHashSet<>(a);
        copy.retainAll(b);
        System.out.println("4: a abhi bhi   " + a);

        Resume resume = new Resume("Monaz");
        resume.addSkill(new Skill("java", 4));
        resume.addSkill(new Skill("spring", 3));
        resume.addSkill(new Skill("mysql", 3));

        JobDescription jd = new JobDescription("Java Developer", "TCS");
        jd.addRequiredSkill("Java");
        jd.addRequiredSkill("Spring");
        jd.addRequiredSkill("Docker");
        jd.addRequiredSkill("Kafka");
        jd.addRequiredSkill("java");

        System.out.println("5: matched " + SkillGapAnalyzer.matched(resume, jd));
        System.out.println("5: missing " + SkillGapAnalyzer.missing(resume, jd));
        System.out.println("5: match % " + SkillGapAnalyzer.matchPercentage(resume, jd));

        Set<Skill> skillSet = new LinkedHashSet<>();
        skillSet.add(new Skill("java", 4));
        skillSet.add(new Skill("Java", 2));
        System.out.println("6: Set<Skill> size " + skillSet.size());
    }
}