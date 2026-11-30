package com.jobfit_ai_backend.corejava;

import com.jobfit_ai_backend.corejava.parser.ResumeParser;
import com.jobfit_ai_backend.corejava.parser.ResumeParserFactory;
import com.jobfit_ai_backend.corejava.parser.UnsupportedFileTypeException;

public class ParserDemo {
    public static void main(String[] args) {
        String[] files = { "monaz.pdf", "ali.docx", "notes.txt" };

        for (int i = 0; i < files.length; i++) {
            try {
                ResumeParser parser = ResumeParserFactory.getParser(files[i]);
                System.out.println(parser.parse(files[i]));
            } catch (UnsupportedFileTypeException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}