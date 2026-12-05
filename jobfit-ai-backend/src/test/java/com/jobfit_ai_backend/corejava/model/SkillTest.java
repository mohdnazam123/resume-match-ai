package com.jobfit_ai_backend.corejava.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SkillTest {

    @Test
    void normalizesNameAndKeepsLevel() {
        Skill skill = new Skill("  Java ", 4);
        assertEquals("java", skill.getName());
        assertEquals(4, skill.getLevel());
    }

    @Test
    void blankNameThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Skill("  ", 3));
    }

    @Test
    void nullNameThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Skill(null, 3));
    }

    @Test
    void levelBelowOneThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Skill("java", 0));
    }

    @Test
    void levelAboveFiveThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Skill("java", 6));
    }

    @Test
    void errorMessageMentionsBadLevel() {
        IllegalArgumentException e =
                assertThrows(IllegalArgumentException.class, () -> new Skill("java", 99));
        assertTrue(e.getMessage().contains("99"));
    }

    @Test
    void sameNameDifferentLevelAreEqual() {
        Skill a = new Skill("java", 4);
        Skill b = new Skill("Java", 2);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void differentNamesAreNotEqual() {
        assertNotEquals(new Skill("java", 4), new Skill("spring", 4));
    }

    @Test
    void sortsByNameAlphabetically() {
        assertTrue(new Skill("docker", 1).compareTo(new Skill("java", 1)) < 0);
    }
}