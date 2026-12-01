package com.jobfit_ai_backend.corejava;

import com.jobfit_ai_backend.corejava.model.Resume;
import com.jobfit_ai_backend.corejava.model.Skill;

import java.util.ArrayList;
import java.util.List;

public class ListDemo {
    public static void main(String[] args) {

        List<String> names = new ArrayList<>();
        names.add("java");
        names.add("spring");
        names.add("mysql");
        System.out.println("1: " + names + " size=" + names.size());

        names.add(1, "docker");
 h       System.out.println("2: " + names);

        names.set(0, "kotlin");
        System.out.println("3: " + names);

        names.remove("mysql");
        names.remove(0);
        System.out.println("4: " + names);

        System.out.println("5: " + names.contains("docker") + " "
                + names.indexOf("spring") + " " + names.isEmpty());

        Resume r = new Resume("Monaz");
        for (int i = 1; i <= 12; i++) {
            r.addSkill(new Skill("skill" + i, 3));
        }
        System.out.println("6: skills = " + r.getSkillCount());

        try {
            r.getSkills().add(new Skill("x", 1));
        } catch (UnsupportedOperationException e) {
            System.out.println("7: bahar se list nahi badal sakte");
        }

        Resume r2 = new Resume("Ali");
        r2.addSkill(new Skill("java", 4));
        System.out.println("8: " + r2.getSkills().contains(new Skill("java", 4)));
        System.out.println("9: " + r2.hasSkill("java"));
        System.out.println("10: " + r2.removeSkill("java") + " " + r2.getSkillCount());
    }
}