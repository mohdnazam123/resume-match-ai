package com.jobfit_ai_backend.corejava.parser;

public class ResumeParserFactory {

    private static final ResumeParser[] PARSERS = {
            new PdfResumeParser(),
            new DocxResumeParser()
    };

    public static ResumeParser getParser(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException("File ka naam khali nahi ho sakta");
        }
        for (int i = 0; i < PARSERS.length; i++) {
            if (PARSERS[i].supports(fileName)) {
                return PARSERS[i];
            }
        }
        throw new UnsupportedFileTypeException(fileName);
    }
}