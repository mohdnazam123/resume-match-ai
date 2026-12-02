package com.jobfit_ai_backend.corejava;

import com.jobfit_ai_backend.corejava.model.Skill;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class EqualsDemo {

    // Bug wali class: equals likha, hashCode bhool gaye
    static class BadSkill {
        private final String name;

        BadSkill(String name) {
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            return name.equals(((BadSkill) o).name);
        }
    }

    public static void main(String[] args) {

        Skill a = new Skill("java", 4);
        Skill b = new Skill("Java", 2);
        Skill c = new Skill("spring", 4);

        System.out.println("1: a == b -> " + (a == b));
        System.out.println("2: a.equals(b) -> " + a.equals(b));
        System.out.println("3: a.equals(c) -> " + a.equals(c));
        System.out.println("4: a.equals(null) -> " + a.equals(null));
        System.out.println("5: a.equals(\"java\") -> " + a.equals("java"));
        System.out.println("6: hashCode same -> " + (a.hashCode() == b.hashCode()));

        List<Skill> list = new ArrayList<>();
        list.add(a);
        System.out.println("7: list.contains -> " + list.contains(new Skill("java", 1)));

        Set<Skill> set = new HashSet<>();
        set.add(a);
        set.add(b);
        set.add(c);
        System.out.println("8: HashSet size -> " + set.size());

        Map<Skill, String> notes = new HashMap<>();
        notes.put(a, "backend language");
        System.out.println("9: map.get -> " + notes.get(new Skill("JAVA", 5)));

        Set<BadSkill> badSet = new HashSet<>();
        badSet.add(new BadSkill("java"));
        badSet.add(new BadSkill("java"));
        System.out.println("10: BadSkill set size -> " + badSet.size() + " (1 hona chahiye)");
        System.out.println("11: BadSkill contains -> "
                + badSet.contains(new BadSkill("java")) + " (true hona chahiye)");
    }
}