package com.jobfit_ai_backend.corejava;

import com.jobfit_ai_backend.corejava.parser.PdfResumeParser;
import com.jobfit_ai_backend.corejava.parser.ResumeParser;

public class ParserDemo {
    public static void main(String[] args) {
        ResumeParser parser = new PdfResumeParser();

        System.out.println(parser.supports("monaz.pdf"));
        System.out.println(parser.supports("monaz.docx"));
        System.out.println(parser.parse("monaz.pdf"));
    }
}