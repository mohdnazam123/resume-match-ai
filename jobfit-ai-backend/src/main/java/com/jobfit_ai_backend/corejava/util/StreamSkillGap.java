package com.jobfit_ai_backend.corejava.util;

import com.jobfit_ai_backend.corejava.model.JobDescription;
import com.jobfit_ai_backend.corejava.model.Resume;
import com.jobfit_ai_backend.corejava.model.Skill;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class StreamSkillGap {

    public static Set<String> resumeSkillNames(Resume resume) {
        return resume.getSkills().stream()
                .map(Skill::getName)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    public static Set<String> jdSkillNames(JobDescription jd) {
        return IntStream.range(0, jd.getSkillCount())
                .mapToObj(jd::getRequiredSkill)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    public static Set<String> matched(Resume resume, JobDescription jd) {
        Set<String> have = resumeSkillNames(resume);
        return jdSkillNames(jd).stream()
                .filter(have::contains)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    public static Set<String> missing(Resume resume, JobDescription jd) {
        Set<String> have = resumeSkillNames(resume);
        return jdSkillNames(jd).stream()
                .filter(name -> !have.contains(name))
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    public static Set<String> extra(Resume resume, JobDescription jd) {
        Set<String> need = jdSkillNames(jd);
        return resumeSkillNames(resume).stream()
                .filter(name -> !need.contains(name))
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    public static double matchPercentage(Resume resume, JobDescription jd) {
        Set<String> required = jdSkillNames(jd);
        if (required.isEmpty()) {
            return 0.0;
        }
        return matched(resume, jd).size() * 100.0 / required.size();
    }
    public static String joinNames(List<Skill> skills, int minLevel) {
        if (skills == null) {
            return "";
        }
        return skills.stream()
                .filter(s -> s.getLevel() >= minLevel)
                .map(Skill::getName)
                .sorted()
                .collect(Collectors.joining(", "));
    }
}