package com.jobfit_ai_backend.corejava.util;

import com.jobfit_ai_backend.corejava.model.JobDescription;
import com.jobfit_ai_backend.corejava.model.Resume;
import com.jobfit_ai_backend.corejava.model.Skill;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SkillMatcherParameterizedTest {

    @ParameterizedTest(name = "JD [{0}] -> {1}%")
    @CsvSource(delimiter = '|', value = {
            "java,spring,docker,kafka | 50.0",
            "java,spring | 100.0",
            "python | 0.0",
            "java,docker,kafka | 33.333"
    })
    void matchPercentage(String jdSkills, double expected) {
        Resume resume = new Resume("Monaz");
        resume.addSkill(new Skill("java", 4));
        resume.addSkill(new Skill("spring", 3));
        resume.addSkill(new Skill("mysql", 3));

        JobDescription jd = new JobDescription("Developer", "TCS");
        for (String skill : jdSkills.split(",")) {
            jd.addRequiredSkill(skill);
        }

        assertEquals(expected, SkillMatcher.matchPercentage(resume, jd), 0.01);
    }
}