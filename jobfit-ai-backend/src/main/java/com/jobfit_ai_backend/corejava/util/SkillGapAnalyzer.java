package com.jobfit_ai_backend.corejava.util;

import com.jobfit_ai_backend.corejava.model.JobDescription;
import com.jobfit_ai_backend.corejava.model.Resume;
import com.jobfit_ai_backend.corejava.model.Skill;

import java.util.LinkedHashSet;
import java.util.Set;

public class SkillGapAnalyzer {

    public static Set<String> resumeSkillNames(Resume resume) {
        Set<String> names = new LinkedHashSet<>();
        for (Skill skill : resume.getSkills()) {
            names.add(skill.getName());
        }
        return names;
    }

    public static Set<String> jdSkillNames(JobDescription jd) {
        Set<String> names = new LinkedHashSet<>();
        for (int i = 0; i < jd.getSkillCount(); i++) {
            names.add(jd.getRequiredSkill(i));
        }
        return names;
    }

    public static Set<String> matched(Resume resume, JobDescription jd) {
        Set<String> result = jdSkillNames(jd);
        result.retainAll(resumeSkillNames(resume));
        return result;
    }

    public static Set<String> missing(Resume resume, JobDescription jd) {
        Set<String> result = jdSkillNames(jd);
        result.removeAll(resumeSkillNames(resume));
        return result;
    }

    public static double matchPercentage(Resume resume, JobDescription jd) {
        Set<String> required = jdSkillNames(jd);
        if (required.isEmpty()) {
            return 0.0;
        }
        return matched(resume, jd).size() * 100.0 / required.size();
    }
}