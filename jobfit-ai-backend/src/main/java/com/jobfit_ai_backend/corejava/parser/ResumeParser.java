package com.jobfit_ai_backend.corejava.parser;

public interface ResumeParser {

    String parse(String fileName);

    boolean supports(String fileName);
}