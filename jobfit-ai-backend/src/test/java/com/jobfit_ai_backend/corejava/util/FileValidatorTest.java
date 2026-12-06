package com.jobfit_ai_backend.corejava.util;

import com.jobfit_ai_backend.corejava.exception.InvalidFileException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileValidatorTest {

    @TempDir
    Path tempDir;

    @Test
    void zeroSizeIsRejected() {
        InvalidFileException e = assertThrows(InvalidFileException.class,
                () -> FileValidator.validate("cv.pdf", 0));
        assertTrue(e.getMessage().contains("khali"));
    }

    @Test
    void negativeSizeIsRejected() {
        assertThrows(InvalidFileException.class, () -> FileValidator.validate("cv.pdf", -5));
    }

    @Test
    void exactlyMaxSizeIsAllowed() {
        assertDoesNotThrow(() -> FileValidator.validate("cv.pdf", FileValidator.MAX_SIZE_BYTES));
    }

    @Test
    void oneByteOverMaxIsRejected() {
        InvalidFileException e = assertThrows(InvalidFileException.class,
                () -> FileValidator.validate("cv.pdf", FileValidator.MAX_SIZE_BYTES + 1));
        assertTrue(e.getMessage().contains("limit 2048 KB"));
    }

    @Test
    void validNameAndSizeIsAccepted() {
        assertDoesNotThrow(() -> FileValidator.validate("cv.pdf", 500L * 1024));
    }

    @Test
    void nullPathIsRejected() {
        assertThrows(InvalidFileException.class, () -> FileValidator.validate((Path) null));
    }

    @Test
    void missingFileIsRejected() {
        Path missing = tempDir.resolve("missing.pdf");
        InvalidFileException e = assertThrows(InvalidFileException.class,
                () -> FileValidator.validate(missing));
        assertTrue(e.getMessage().contains("exist nahi"));
    }

    @Test
    void emptyFileOnDiskIsRejected() throws IOException {
        Path file = Files.createFile(tempDir.resolve("cv.pdf"));
        InvalidFileException e = assertThrows(InvalidFileException.class,
                () -> FileValidator.validate(file));
        assertTrue(e.getMessage().contains("khali"));
    }

    @Test
    void realFileOnDiskIsAccepted() throws IOException {
        Path file = tempDir.resolve("cv.pdf");
        Files.writeString(file, "Java Spring MySQL");
        assertDoesNotThrow(() -> FileValidator.validate(file));
    }
}