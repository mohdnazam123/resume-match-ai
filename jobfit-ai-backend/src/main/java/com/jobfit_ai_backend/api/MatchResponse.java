package com.jobfit_ai_backend.api;

import java.util.List;

public record MatchResponse(
        List<String> matched,
        List<String> missing,
        List<String> extra,
        double matchPercentage,
        String strongestSkill) {
}