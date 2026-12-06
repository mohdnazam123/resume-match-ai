package com.jobfit_ai_backend.corejava.util;

import com.jobfit_ai_backend.corejava.model.JobDescription;
import com.jobfit_ai_backend.corejava.model.Resume;
import com.jobfit_ai_backend.corejava.model.Skill;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StreamSkillGapTest {

    private Resume resume;
    private JobDescription jd;

    @BeforeEach
    void setUp() {
        resume = new Resume("Monaz");
        resume.addSkill(new Skill("java", 4));
        resume.addSkill(new Skill("spring", 3));
        resume.addSkill(new Skill("mysql", 3));

        jd = new JobDescription("Java Developer", "TCS");
        jd.addRequiredSkill("Java");
        jd.addRequiredSkill("Spring");
        jd.addRequiredSkill("Docker");
        jd.addRequiredSkill("Kafka");
    }

    @Nested
    @DisplayName("matched, missing, extra")
    class Gap {

        @Test
        void matched() {
            assertEquals(List.of("java", "spring"), List.copyOf(StreamSkillGap.matched(resume, jd)));
        }

        @Test
        void missing() {
            assertEquals(List.of("docker", "kafka"), List.copyOf(StreamSkillGap.missing(resume, jd)));
        }

        @Test
        void extra() {
            assertEquals(List.of("mysql"), List.copyOf(StreamSkillGap.extra(resume, jd)));
        }
    }

    @Nested
    @DisplayName("match percentage")
    class Percentage {

        @Test
        void half() {
            assertEquals(50.0, StreamSkillGap.matchPercentage(resume, jd), 0.001);
        }

        @Test
        void duplicateJdSkillsCountOnce() {
            JobDescription dup = new JobDescription("Dev", "TCS");
            dup.addRequiredSkill("Java");
            dup.addRequiredSkill("java");
            dup.addRequiredSkill("Spring");
            dup.addRequiredSkill("Docker");
            assertEquals(66.667, StreamSkillGap.matchPercentage(resume, dup), 0.01);
        }

        @Test
        void emptyJdGivesZero() {
            assertEquals(0.0, StreamSkillGap.matchPercentage(resume, new JobDescription("Intern")), 0.001);
        }
    }

    @Nested
    @DisplayName("joinNames")
    class JoinNames {

        private final List<Skill> skills = List.of(
                new Skill("spring", 3), new Skill("java", 4), new Skill("mysql", 3),
                new Skill("docker", 2), new Skill("kafka", 1));

        @Test
        void sortedStrongSkills() {
            assertEquals("java, mysql, spring", StreamSkillGap.joinNames(skills, 3));
        }

        @Test
        void nobodyStrongEnoughGivesEmpty() {
            assertEquals("", StreamSkillGap.joinNames(skills, 5));
        }

        @Test
        void nullListGivesEmpty() {
            assertEquals("", StreamSkillGap.joinNames(null, 3));
        }
    }
}