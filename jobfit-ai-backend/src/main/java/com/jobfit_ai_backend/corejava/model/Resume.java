package com.jobfit_ai_backend.corejava.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class Resume extends BaseEntity {

    private String candidateName;
    private final List<Skill> skills = new ArrayList<>();

    public Resume(String candidateName) {
        super();
        if (candidateName == null || candidateName.isBlank()) {
            throw new IllegalArgumentException("Candidate ka naam khali nahi ho sakta");
        }
        this.candidateName = candidateName.trim();
    }

    public void addSkill(Skill skill) {
        if (skill == null) {
            throw new IllegalArgumentException("Skill null nahi ho sakti");
        }
        skills.add(skill);
    }

    public boolean removeSkill(String skillName) {
        if (skillName == null || skillName.isBlank()) {
            return false;
        }
        String target = skillName.trim().toLowerCase();
        for (int i = 0; i < skills.size(); i++) {
            if (skills.get(i).getName().equals(target)) {
                skills.remove(i);
                return true;
            }
        }
        return false;
    }

    public String getCandidateName() {
        return candidateName;
    }

    public int getSkillCount() {
        return skills.size();
    }

    public Skill getSkill(int index) {
        if (index < 0 || index >= skills.size()) {
            throw new IndexOutOfBoundsException("Galat index: " + index);
        }
        return skills.get(index);
    }

    public List<Skill> getSkills() {
        return Collections.unmodifiableList(skills);
    }

    public boolean hasSkill(String skillName) {
        if (skillName == null || skillName.isBlank()) {
            return false;
        }
        String target = skillName.trim().toLowerCase();
        for (Skill skill : skills) {
            if (skill.getName().equals(target)) {
                return true;
            }
        }
        return false;
    }
    public Optional<Skill> findSkill(String skillName) {
        if (skillName == null || skillName.isBlank()) {
            return Optional.empty();
        }
        String target = skillName.trim().toLowerCase();
        return skills.stream()
                .filter(s -> s.getName().equals(target))
                .findFirst();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Resume of ").append(candidateName)
                .append(" (").append(skills.size()).append(" skills): ");
        for (int i = 0; i < skills.size(); i++) {
            sb.append(skills.get(i).getName());
            if (i < skills.size() - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }
}