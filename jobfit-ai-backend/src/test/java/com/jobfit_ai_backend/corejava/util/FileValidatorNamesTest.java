package com.jobfit_ai_backend.corejava.util;

import com.jobfit_ai_backend.corejava.exception.InvalidFileException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FileValidatorNamesTest {

    @ParameterizedTest(name = "{0} allowed hai")
    @ValueSource(strings = {"resume.pdf", "RESUME.PDF", "cv.docx", "my.resume.final.pdf"})
    void validNamesAreAccepted(String name) {
        assertDoesNotThrow(() -> FileValidator.validate(name));
    }

    @ParameterizedTest(name = "{0} rejected hai")
    @ValueSource(strings = {"virus.exe", "notes.txt", "resume.pdf.exe", "noextension", ".pdf", ".docx"})
    void invalidNamesAreRejected(String name) {
        assertThrows(InvalidFileException.class, () -> FileValidator.validate(name));
    }

    @ParameterizedTest(name = "[{0}] khali/null rejected hai")
    @NullAndEmptySource
    @ValueSource(strings = {"  "})
    void blankOrNullNamesAreRejected(String name) {
        assertThrows(InvalidFileException.class, () -> FileValidator.validate(name));
    }
}