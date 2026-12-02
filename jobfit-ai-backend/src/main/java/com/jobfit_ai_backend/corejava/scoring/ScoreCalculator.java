package com.jobfit_ai_backend.corejava.scoring;

import com.jobfit_ai_backend.corejava.model.JobDescription;
import com.jobfit_ai_backend.corejava.model.Resume;

import java.util.ArrayList;
import java.util.List;

public class ScoreCalculator {

    private final List<ScoringRule> rules = new ArrayList<>();
    private final List<Double> weights = new ArrayList<>();

    public void addRule(ScoringRule rule, double weight) {
        if (rule == null) {
            throw new IllegalArgumentException("Rule null nahi ho sakti");
        }
        if (weight <= 0) {
            throw new IllegalArgumentException("Weight 0 se bada hona chahiye");
        }
        rules.add(rule);
        weights.add(weight);
    }

    public double calculate(Resume resume, JobDescription jd) {
        double weightedSum = 0.0;
        double totalWeight = 0.0;
        for (int i = 0; i < rules.size(); i++) {
            weightedSum += rules.get(i).apply(resume, jd) * weights.get(i);
            totalWeight += weights.get(i);
        }
        if (totalWeight == 0) {
            return 0.0;
        }
        return weightedSum / totalWeight;
    }
}