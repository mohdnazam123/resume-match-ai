package com.jobfit_ai_backend.corejava.util;

import com.jobfit_ai_backend.corejava.exception.InvalidFileException;
import com.jobfit_ai_backend.corejava.exception.ParsingException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileValidator {

    public static final long MAX_SIZE_BYTES = 2L * 1024 * 1024;
    private static final String[] ALLOWED_EXTENSIONS = { ".pdf", ".docx" };

    // Overload 1: sirf naam check
    public static void validate(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            throw new InvalidFileException("File ka naam khali hai");
        }
        String name = fileName.trim().toLowerCase();

        for (int i = 0; i < ALLOWED_EXTENSIONS.length; i++) {
            String ext = ALLOWED_EXTENSIONS[i];
            if (name.endsWith(ext)) {
                if (name.length() == ext.length()) {
                    throw new InvalidFileException("File ka naam sirf extension hai: " + fileName);
                }
                return;
            }
        }
        throw new InvalidFileException("Sirf PDF ya DOCX allowed hai: " + fileName);
    }

    // Overload 2: naam + size
    public static void validate(String fileName, long sizeBytes) {
        validate(fileName);
        if (sizeBytes <= 0) {
            throw new InvalidFileException("File khali hai: " + fileName);
        }
        if (sizeBytes > MAX_SIZE_BYTES) {
            throw new InvalidFileException("File bahut badi hai (" + sizeBytes / 1024
                    + " KB), limit " + MAX_SIZE_BYTES / 1024 + " KB");
        }
    }

    // Overload 3: asli file (disk par)
    public static void validate(Path path) {
        if (path == null) {
            throw new InvalidFileException("File path null hai");
        }
        if (!Files.exists(path)) {
            throw new InvalidFileException("File exist nahi karti: " + path.getFileName());
        }
        try {
            validate(path.getFileName().toString(), Files.size(path));
        } catch (IOException e) {
            throw new ParsingException("File ka size nahi pata chala: " + path, e);
        }
    }
}