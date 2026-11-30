package com.jobfit_ai_backend.corejava.model;

public class Resume extends BaseEntity {

    private String candidateName;
    private Skill[] skills;
    private int skillCount;

    public Resume(String candidateName) {
        super();
        if (candidateName == null || candidateName.isBlank()) {
            throw new IllegalArgumentException("Candidate ka naam khali nahi ho sakta");
        }
        this.candidateName = candidateName.trim();
        this.skills = new Skill[10];
        this.skillCount = 0;
    }

    public void addSkill(Skill skill) {
        if (skill == null) {
            throw new IllegalArgumentException("Skill null nahi ho sakti");
        }
        if (skillCount == skills.length) {
            throw new IllegalStateException("Resume mein 10 se zyada skills nahi aa sakti");
        }
        skills[skillCount] = skill;
        skillCount++;
    }

    public String getCandidateName() {
        return candidateName;
    }

    public int getSkillCount() {
        return skillCount;
    }

    public Skill getSkill(int index) {
        if (index < 0 || index >= skillCount) {
            throw new IndexOutOfBoundsException("Galat index: " + index);
        }
        return skills[index];
    }

    public boolean hasSkill(String skillName) {
        if (skillName == null || skillName.isBlank()) {
            return false;
        }
        String target = skillName.trim().toLowerCase();
        for (int i = 0; i < skillCount; i++) {
            if (skills[i].getName().equals(target)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Resume of ").append(candidateName).append(" (").append(skillCount).append(" skills): ");
        for (int i = 0; i < skillCount; i++) {
            sb.append(skills[i].getName());
            if (i < skillCount - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }
}