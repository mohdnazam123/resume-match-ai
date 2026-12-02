package com.jobfit_ai_backend.corejava.scoring;

import com.jobfit_ai_backend.corejava.model.JobDescription;
import com.jobfit_ai_backend.corejava.model.Resume;

@FunctionalInterface
public interface ScoringRule {

    double apply(Resume resume, JobDescription jd);
}