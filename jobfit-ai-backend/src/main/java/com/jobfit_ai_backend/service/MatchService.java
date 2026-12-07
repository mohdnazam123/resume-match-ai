package com.jobfit_ai_backend.service;

import com.jobfit_ai_backend.api.MatchRequest;
import com.jobfit_ai_backend.api.MatchResponse;
import com.jobfit_ai_backend.corejava.model.JobDescription;
import com.jobfit_ai_backend.corejava.model.Resume;
import com.jobfit_ai_backend.corejava.model.Skill;
import com.jobfit_ai_backend.corejava.util.StreamSkillGap;
import com.jobfit_ai_backend.corejava.util.StreamSkillMatcher;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MatchService {

    public MatchResponse match(MatchRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request khali hai");
        }

        Resume resume = new Resume(request.candidateName());
        if (request.resumeSkills() != null) {
            for (MatchRequest.SkillInput input : request.resumeSkills()) {
                resume.addSkill(new Skill(input.name(), input.level()));
            }
        }

        JobDescription jd = hasText(request.company())
                ? new JobDescription(request.jobTitle(), request.company())
                : new JobDescription(request.jobTitle());
        if (request.jdSkills() != null) {
            for (String skill : request.jdSkills()) {
                jd.addRequiredSkill(skill);
            }
        }

        return new MatchResponse(
                List.copyOf(StreamSkillGap.matched(resume, jd)),
                List.copyOf(StreamSkillGap.missing(resume, jd)),
                List.copyOf(StreamSkillGap.extra(resume, jd)),
                StreamSkillGap.matchPercentage(resume, jd),
                StreamSkillMatcher.strongestMatchedSkill(resume, jd).map(Skill::getName).orElse(null));
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}