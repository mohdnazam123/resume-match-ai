package com.jobfit_ai_backend.corejava.parser;

public class DocxResumeParser implements ResumeParser {

    @Override
    public boolean supports(String fileName) {
        return fileName != null && fileName.toLowerCase().endsWith(".docx");
    }

    @Override
    public String parse(String fileName) {
        return "DOCX text from " + fileName;
    }
}