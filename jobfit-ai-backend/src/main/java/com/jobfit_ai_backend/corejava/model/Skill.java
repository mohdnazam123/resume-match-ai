package com.jobfit_ai_backend.corejava.model;

public class Skill {

    private String name;
    private int level;

    public Skill(String name, int level) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Skill name khali nahi ho sakta");
        }
        if (level < 1 || level > 5) {
            throw new IllegalArgumentException("Level 1 se 5 ke beech hona chahiye, mila: " + level);
        }
        this.name = name.trim().toLowerCase();
        this.level = level;
    }

    public String getName() {
        return name;
    }

    public int getLevel() {
        return level;
    }

    @Override
    public String toString() {
        return "Skill{name='" + name + "', level=" + level + "}";
    }
}