package com.jobfit_ai_backend.corejava.parser;

public class PdfResumeParser implements ResumeParser {

    @Override
    public boolean supports(String fileName) {
        return fileName != null && fileName.toLowerCase().endsWith(".pdf");
    }

    @Override
    public String parse(String fileName) {
        return "PDF text from " + fileName;
    }
}