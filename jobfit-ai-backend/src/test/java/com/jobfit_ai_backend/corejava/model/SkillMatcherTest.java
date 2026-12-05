package com.jobfit_ai_backend.corejava.util;

import com.jobfit_ai_backend.corejava.model.JobDescription;
import com.jobfit_ai_backend.corejava.model.Resume;
import com.jobfit_ai_backend.corejava.model.Skill;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SkillMatcherTest {

    private Resume resume;

    @BeforeEach
    void setUp() {
        resume = new Resume("Monaz");
        resume.addSkill(new Skill("java", 4));
        resume.addSkill(new Skill("spring", 3));
        resume.addSkill(new Skill("mysql", 3));
    }

    private JobDescription jd(String... skills) {
        JobDescription jd = new JobDescription("Developer", "TCS");
        for (String skill : skills) {
            jd.addRequiredSkill(skill);
        }
        return jd;
    }

    @Test
    void halfMatch() {
        JobDescription jd = jd("Java", "Spring", "Docker", "Kafka");
        assertEquals(2, SkillMatcher.countMatched(resume, jd));
        assertEquals(50.0, SkillMatcher.matchPercentage(resume, jd), 0.001);
    }

    @Test
    void fullMatch() {
        assertEquals(100.0, SkillMatcher.matchPercentage(resume, jd("java", "spring")), 0.001);
    }

    @Test
    void noMatch() {
        assertEquals(0.0, SkillMatcher.matchPercentage(resume, jd("python")), 0.001);
    }

    @Test
    void jdWithoutSkillsGivesZeroNotCrash() {
        assertEquals(0.0, SkillMatcher.matchPercentage(resume, new JobDescription("Intern")), 0.001);
    }

    @Test
    void oneOutOfThreeIsNotRoundedDown() {
        assertEquals(33.333, SkillMatcher.matchPercentage(resume, jd("java", "docker", "kafka")), 0.01);
    }
}