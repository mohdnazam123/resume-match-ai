package com.jobfit_ai_backend.corejava;

import com.jobfit_ai_backend.corejava.exception.InvalidFileException;
import com.jobfit_ai_backend.corejava.exception.ResumeException;
import com.jobfit_ai_backend.corejava.parser.ResumeParser;
import com.jobfit_ai_backend.corejava.parser.ResumeParserFactory;
import com.jobfit_ai_backend.corejava.util.FileValidator;

public class PipelineDemo {

    static String process(String fileName, long sizeBytes) {
        FileValidator.validate(fileName, sizeBytes);
        ResumeParser parser = ResumeParserFactory.getParser(fileName);
        return parser.parse(fileName);
    }

    public static void main(String[] args) {
        String[] names = { "monaz.pdf", "ali.docx", "virus.exe", "big.pdf", "empty.pdf", "notes.txt" };
        long[] sizes = { 200_000, 150_000, 1_000, 5_000_000, 0, 1_000 };

        for (int i = 0; i < names.length; i++) {
            try {
                System.out.println(names[i] + " -> " + process(names[i], sizes[i]));
            } catch (InvalidFileException e) {
                System.out.println(names[i] + " -> REJECT: " + e.getMessage());
            } catch (ResumeException e) {
                System.out.println(names[i] + " -> ERROR: " + e.getMessage());
            }
        }
    }
}