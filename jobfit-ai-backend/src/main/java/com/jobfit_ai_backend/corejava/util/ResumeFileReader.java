package com.jobfit_ai_backend.corejava.util;

import com.jobfit_ai_backend.corejava.exception.ParsingException;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class ResumeFileReader {

    public static String readText(String path) {
        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException("File path khali nahi ho sakta");
        }

        StringBuilder sb = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        } catch (IOException e) {
            throw new ParsingException("File padh nahi paye: " + path, e);
        }

        return sb.toString().trim();
    }
}