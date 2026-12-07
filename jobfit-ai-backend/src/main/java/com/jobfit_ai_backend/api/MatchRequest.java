package com.jobfit_ai_backend.api;

import java.util.List;

public record MatchRequest(
        String candidateName,
        List<SkillInput> resumeSkills,
        String jobTitle,
        String company,
        List<String> jdSkills) {

    public record SkillInput(String name, int level) {
    }
}