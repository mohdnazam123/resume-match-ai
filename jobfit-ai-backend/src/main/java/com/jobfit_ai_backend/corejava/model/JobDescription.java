package com.jobfit_ai_backend.corejava.model;

public class JobDescription {

    private String title;
    private String company;
    private String[] requiredSkills;
    private int skillCount;

    // Constructor chaining: do parameter wala, teen parameter wale ko call karta hai
    public JobDescription(String title) {
        this(title, "Unknown");
    }

    public JobDescription(String title, String company) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Job title khali nahi ho sakta");
        }
        if (company == null || company.isBlank()) {
            throw new IllegalArgumentException("Company ka naam khali nahi ho sakta");
        }
        this.title = title.trim();
        this.company = company.trim();
        this.requiredSkills = new String[10];
        this.skillCount = 0;
    }

    public void addRequiredSkill(String skillName) {
        if (skillName == null || skillName.isBlank()) {
            throw new IllegalArgumentException("Skill ka naam khali nahi ho sakta");
        }
        if (skillCount == requiredSkills.length) {
            throw new IllegalStateException("JD mein 10 se zyada skills nahi aa sakti");
        }
        requiredSkills[skillCount] = skillName.trim().toLowerCase();
        skillCount++;
    }

    public String getTitle() {
        return title;
    }

    public String getCompany() {
        return company;
    }

    public int getSkillCount() {
        return skillCount;
    }

    public String getRequiredSkill(int index) {
        if (index < 0 || index >= skillCount) {
            throw new IndexOutOfBoundsException("Galat index: " + index);
        }
        return requiredSkills[index];
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(title).append(" at ").append(company).append(" (").append(skillCount).append(" required skills): ");
        for (int i = 0; i < skillCount; i++) {
            sb.append(requiredSkills[i]);
            if (i < skillCount - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }
}