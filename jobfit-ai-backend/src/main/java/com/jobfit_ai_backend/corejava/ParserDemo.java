package com.jobfit_ai_backend.corejava;

import com.jobfit_ai_backend.corejava.parser.DocxResumeParser;
import com.jobfit_ai_backend.corejava.parser.PdfResumeParser;
import com.jobfit_ai_backend.corejava.parser.ResumeParser;

public class ParserDemo {
    public static void main(String[] args) {
        ResumeParser[] parsers = { new PdfResumeParser(), new DocxResumeParser() };

        String[] files = { "monaz.pdf", "ali.docx", "notes.txt" };

        for (int i = 0; i < files.length; i++) {
            String file = files[i];
            boolean handled = false;

            for (int j = 0; j < parsers.length; j++) {
                ResumeParser parser = parsers[j];
                if (parser.supports(file)) {
                    System.out.println(parser.parse(file));
                    handled = true;
                    break;
                }
            }

            if (!handled) {
                System.out.println("Koi parser nahi mila: " + file);
            }
        }
    }
}