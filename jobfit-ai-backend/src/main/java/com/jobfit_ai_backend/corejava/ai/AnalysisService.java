package com.jobfit_ai_backend.corejava.ai;

import com.jobfit_ai_backend.corejava.exception.InvalidResumeException;
import com.jobfit_ai_backend.corejava.util.KeywordExtractor;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

public class AnalysisService {

    private final AiProvider primary;
    private final AiProvider fallback;

    public AnalysisService(AiProvider primary, AiProvider fallback) {
        if (primary == null || fallback == null) {
            throw new IllegalArgumentException("Dono AI providers chahiye");
        }
        this.primary = primary;
        this.fallback = fallback;
    }

    public AnalysisResult analyze(String resumeText, String jdText) {
        if (resumeText == null || resumeText.isBlank()) {
            throw new InvalidResumeException("Resume ka text khali hai");
        }
        if (jdText == null || jdText.isBlank()) {
            throw new IllegalArgumentException("Job description khali hai");
        }

        double score = keywordScore(resumeText, jdText);

        try {
            String suggestions = primary.analyze(resumeText, jdText);
            return new AnalysisResult(score, suggestions, primary.name());
        } catch (AiProviderException primaryError) {
            try {
                String suggestions = fallback.analyze(resumeText, jdText);
                return new AnalysisResult(score, suggestions, fallback.name());
            } catch (AiProviderException fallbackError) {
                throw new AiProviderException("Dono AI providers fail hue", fallbackError);
            }
        }
    }

    private static double keywordScore(String resumeText, String jdText) {
        Set<String> resume = new LinkedHashSet<>(Arrays.asList(KeywordExtractor.extract(resumeText)));
        Set<String> jd = new LinkedHashSet<>(Arrays.asList(KeywordExtractor.extract(jdText)));
        if (jd.isEmpty()) {
            return 0.0;
        }
        Set<String> matched = new LinkedHashSet<>(jd);
        matched.retainAll(resume);
        return matched.size() * 100.0 / jd.size();
    }
}