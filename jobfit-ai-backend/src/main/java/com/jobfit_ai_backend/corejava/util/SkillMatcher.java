package com.jobfit_ai_backend.corejava.util;

import com.jobfit_ai_backend.corejava.model.JobDescription;
import com.jobfit_ai_backend.corejava.model.Resume;

public class SkillMatcher {

    public static int countMatched(Resume resume, JobDescription jd) {
        int matched = 0;
        for (int i = 0; i < jd.getSkillCount(); i++) {
            if (resume.hasSkill(jd.getRequiredSkill(i))) {
                matched++;
            }
        }
        return matched;
    }

    public static double matchPercentage(Resume resume, JobDescription jd) {
        if (jd.getSkillCount() == 0) {
            return 0.0;
        }
        return (countMatched(resume, jd) * 100.0) / jd.getSkillCount();
    }
}