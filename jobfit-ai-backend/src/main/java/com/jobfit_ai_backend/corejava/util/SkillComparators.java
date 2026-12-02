package com.jobfit_ai_backend.corejava.util;

import com.jobfit_ai_backend.corejava.model.Skill;

import java.util.Comparator;

public class SkillComparators {

    // Level zyada pehle, barabar ho toh naam A-Z
    public static final Comparator<Skill> BY_LEVEL_DESC = new Comparator<Skill>() {
        @Override
        public int compare(Skill a, Skill b) {
            if (a.getLevel() != b.getLevel()) {
                return Integer.compare(b.getLevel(), a.getLevel());
            }
            return a.getName().compareTo(b.getName());
        }
    };

    // Level kam pehle, barabar ho toh naam A-Z
    public static final Comparator<Skill> BY_LEVEL_ASC = new Comparator<Skill>() {
        @Override
        public int compare(Skill a, Skill b) {
            if (a.getLevel() != b.getLevel()) {
                return Integer.compare(a.getLevel(), b.getLevel());
            }
            return a.getName().compareTo(b.getName());
        }
    };
}