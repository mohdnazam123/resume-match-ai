package com.jobfit_ai_backend.corejava.parser;

public class DocxResumeParser extends AbstractResumeParser {

    public DocxResumeParser() {
        super(".docx");
    }

    @Override
    public String parse(String fileName) {
        return "DOCX text from " + fileName;
    }
}