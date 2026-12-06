package com.jobfit_ai_backend.corejava.ai;

public interface AiProvider {

    String name();

    String analyze(String resumeText, String jdText);
}