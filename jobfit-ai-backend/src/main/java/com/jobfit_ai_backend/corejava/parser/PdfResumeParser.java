package com.jobfit_ai_backend.corejava.parser;

public class PdfResumeParser extends AbstractResumeParser {

    public PdfResumeParser() {
        super(".pdf");
    }

    @Override
    public String parse(String fileName) {
        return "PDF text from " + fileName;
    }
}