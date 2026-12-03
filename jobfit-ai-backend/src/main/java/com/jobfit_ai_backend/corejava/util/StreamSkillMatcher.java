package com.jobfit_ai_backend.corejava.util;

import com.jobfit_ai_backend.corejava.model.JobDescription;
import com.jobfit_ai_backend.corejava.model.Resume;
import com.jobfit_ai_backend.corejava.model.Skill;

import java.util.Comparator;
import java.util.Optional;
import java.util.Set;
import java.util.stream.IntStream;

public class StreamSkillMatcher {

    public static long countMatched(Resume resume, JobDescription jd) {
        return IntStream.range(0, jd.getSkillCount())
                .mapToObj(jd::getRequiredSkill)
                .filter(resume::hasSkill)
                .count();
    }

    public static double matchPercentage(Resume resume, JobDescription jd) {
        if (jd.getSkillCount() == 0) {
            return 0.0;
        }
        return countMatched(resume, jd) * 100.0 / jd.getSkillCount();
    }

    // Resume ki wo skill jo JD ko chahiye aur sabse strong hai. Koi match na ho toh khali.
    public static Optional<Skill> strongestMatchedSkill(Resume resume, JobDescription jd) {
        Set<String> required = StreamSkillGap.jdSkillNames(jd);
        return resume.getSkills().stream()
                .filter(s -> required.contains(s.getName()))
                .max(Comparator.comparingInt(Skill::getLevel));
    }
}