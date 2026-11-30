package com.jobfit_ai_backend.corejava.parser;

public abstract class AbstractResumeParser implements ResumeParser {

    private final String extension;

    protected AbstractResumeParser(String extension) {
        this.extension = extension;
    }

    @Override
    public boolean supports(String fileName) {
        return fileName != null && fileName.toLowerCase().endsWith(extension);
    }
}