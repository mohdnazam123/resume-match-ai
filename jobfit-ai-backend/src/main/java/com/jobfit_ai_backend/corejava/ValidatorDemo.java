package com.jobfit_ai_backend.corejava;

import com.jobfit_ai_backend.corejava.exception.InvalidFileException;
import com.jobfit_ai_backend.corejava.util.FileValidator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ValidatorDemo {

    // Runnable: "ek kaam jo baad mein chalega". Lambda (() -> ...) Week 6 mein detail se aayega
    static void check(String label, Runnable action) {
        try {
            action.run();
            System.out.println(label + ": OK");
        } catch (InvalidFileException e) {
            System.out.println(label + ": " + e.getMessage());
        }
    }

    public static void main(String[] args) throws IOException {

        check("1", () -> FileValidator.validate("resume.pdf"));
        check("2", () -> FileValidator.validate((String) null));
        check("3", () -> FileValidator.validate("resume.exe"));
        check("4", () -> FileValidator.validate(".pdf"));
        check("5", () -> FileValidator.validate("resume.PDF"));
        check("6", () -> FileValidator.validate("cv.pdf", 0));
        check("7", () -> FileValidator.validate("cv.pdf", 3L * 1024 * 1024));
        check("8", () -> FileValidator.validate("cv.pdf", 500L * 1024));

        Path dir = Files.createTempDirectory("jobfit");
        Path file = dir.resolve("cv.pdf");
        Files.createFile(file);

        check("9", () -> FileValidator.validate(file));

        Files.writeString(file, "Java Spring MySQL");
        check("10", () -> FileValidator.validate(file));

        check("11", () -> FileValidator.validate(Path.of("no.pdf")));

        Files.delete(file);
        Files.delete(dir);
    }
}