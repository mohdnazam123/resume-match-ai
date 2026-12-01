package com.jobfit_ai_backend.corejava;

import com.jobfit_ai_backend.corejava.exception.ParsingException;
import com.jobfit_ai_backend.corejava.exception.ResumeException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ChainDemo {

    // Sabse neeche ki layer: asli kaam, checked exception
    static String readFile(String path) throws IOException {
        return Files.readString(Path.of(path));
    }

    // Beech ki layer: checked ko ParsingException mein lapeta, cause ke saath
    static String parseResume(String path) {
        try {
            return readFile(path);
        } catch (IOException e) {
            throw new ParsingException("Resume parse nahi hua: " + path, e);
        }
    }

    // Upar ki layer: ParsingException ko ResumeException mein lapeta
    static String analyze(String path) {
        try {
            return parseResume(path);
        } catch (ParsingException e) {
            throw new ResumeException("Analysis fail hua", e);
        }
    }

    // Bug wali version: cause nahi diya
    static String parseResumeBad(String path) {
        try {
            return readFile(path);
        } catch (IOException e) {
            throw new ParsingException("Resume parse nahi hua: " + path);
        }
    }

    // Chain ke sabse neeche ki asli wajah dhundhta hai
    static Throwable rootCause(Throwable t) {
        Throwable current = t;
        while (current.getCause() != null) {
            current = current.getCause();
        }
        return current;
    }

    public static void main(String[] args) {

        // 1. Poori chain print karo
        try {
            analyze("no-such-file.txt");
        } catch (ResumeException e) {
            System.out.println("1: chain:");
            Throwable t = e;
            int depth = 0;
            while (t != null) {
                System.out.println("   ".repeat(depth) + t.getClass().getSimpleName() + ": " + t.getMessage());
                t = t.getCause();
                depth++;
            }
            Throwable root = rootCause(e);
            System.out.println("1: root cause -> " + root.getClass().getSimpleName());
        }

        // 2. Cause bhool gaye toh asli wajah kho jati hai
        try {
            parseResumeBad("no-such-file.txt");
        } catch (ParsingException e) {
            System.out.println("2: cause hai? " + (e.getCause() != null));
            System.out.println("2: root cause -> " + rootCause(e).getClass().getSimpleName());
        }

        // 3. Multi-catch: ek hi kaam, do exception types
        String[] inputs = { "4", "abc", null };
        for (int i = 0; i < inputs.length; i++) {
            try {
                int level = Integer.parseInt(inputs[i].trim());
                System.out.println("3: level " + level);
            } catch (NumberFormatException | NullPointerException e) {
                System.out.println("3: galat input -> " + e.getClass().getSimpleName());
            }
        }
    }
}