package com.jobfit_ai_backend.corejava.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ResumeTest {

    private Resume resume;

    @BeforeEach
    void setUp() {
        resume = new Resume("Monaz");
        resume.addSkill(new Skill("java", 4));
        resume.addSkill(new Skill("spring", 3));
        resume.addSkill(new Skill("mysql", 3));
    }

    @Test
    void startsWithThreeSkills() {
        assertEquals(3, resume.getSkillCount());
    }

    @Test
    void hasSkillIgnoresCaseAndSpaces() {
        assertTrue(resume.hasSkill("  SPRING "));
        assertFalse(resume.hasSkill("docker"));
        assertFalse(resume.hasSkill(null));
    }

    @Test
    void blankCandidateNameThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Resume("  "));
    }

    @Test
    void nullSkillThrows() {
        assertThrows(IllegalArgumentException.class, () -> resume.addSkill(null));
    }

    @Test
    void getSkillOutOfRangeThrows() {
        assertThrows(IndexOutOfBoundsException.class, () -> resume.getSkill(5));
    }

    @Test
    void removeSkillWorks() {
        assertTrue(resume.removeSkill("java"));
        assertEquals(2, resume.getSkillCount());
        assertFalse(resume.hasSkill("java"));
        assertFalse(resume.removeSkill("docker"));
    }

    @Test
    void getSkillsIsReadOnly() {
        assertThrows(UnsupportedOperationException.class,
                () -> resume.getSkills().add(new Skill("x", 1)));
    }

    @Test
    void findSkillReturnsOptional() {
        assertEquals("java", resume.findSkill("Java").map(Skill::getName).orElse("none"));
        assertTrue(resume.findSkill("docker").isEmpty());
    }

    @Test
    void toStringListsSkills() {
        assertEquals("Resume of Monaz (3 skills): java, spring, mysql", resume.toString());
    }

    @Test
    void eachResumeGetsDifferentId() {
        Resume other = new Resume("Ali");
        assertNotEquals(resume.getId(), other.getId());
    }
}