package com.jobfit_ai_backend.corejava.util;

import com.jobfit_ai_backend.corejava.exception.ParsingException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ResumeFileReaderTest {

    @TempDir
    Path tempDir;

    @Test
    void readsAllLines() throws IOException {
        Path file = tempDir.resolve("resume.txt");
        Files.writeString(file, "Java\nSpring\nMySQL");
        assertEquals("Java\nSpring\nMySQL", ResumeFileReader.readText(file.toString()));
    }

    @Test
    void trimsTrailingNewlines() throws IOException {
        Path file = tempDir.resolve("resume.txt");
        Files.writeString(file, "Java\n\n\n");
        assertEquals("Java", ResumeFileReader.readText(file.toString()));
    }

    @Test
    void emptyFileGivesEmptyString() throws IOException {
        Path file = Files.createFile(tempDir.resolve("empty.txt"));
        assertEquals("", ResumeFileReader.readText(file.toString()));
    }

    @Test
    void missingFileThrowsParsingExceptionWithCause() {
        String path = tempDir.resolve("nope.txt").toString();
        ParsingException e = assertThrows(ParsingException.class, () -> ResumeFileReader.readText(path));
        assertInstanceOf(IOException.class, e.getCause());
    }

    @Test
    void nullPathThrows() {
        assertThrows(IllegalArgumentException.class, () -> ResumeFileReader.readText(null));
    }

    @Test
    void blankPathThrows() {
        assertThrows(IllegalArgumentException.class, () -> ResumeFileReader.readText("   "));
    }
}