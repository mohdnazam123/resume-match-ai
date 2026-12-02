package com.jobfit_ai_backend.corejava.model;

import java.util.Objects;

public class Skill implements Comparable<Skill> {

    private final String name;
    private final int level;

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
    public int compareTo(Skill other) {
        return name.compareTo(other.name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Skill other = (Skill) o;
        return name.equals(other.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    @Override
    public String toString() {
        return "Skill{name='" + name + "', level=" + level + "}";
    }
}