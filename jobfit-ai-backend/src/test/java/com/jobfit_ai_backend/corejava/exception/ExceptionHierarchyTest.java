package com.jobfit_ai_backend.corejava.exception;

import com.jobfit_ai_backend.corejava.parser.UnsupportedFileTypeException;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExceptionHierarchyTest {

    @Test
    void allChildrenAreResumeExceptions() {
        assertAll(
                () -> assertInstanceOf(ResumeException.class, new InvalidResumeException("x")),
                () -> assertInstanceOf(ResumeException.class, new ParsingException("x")),
                () -> assertInstanceOf(ResumeException.class, new InvalidFileException("x")),
                () -> assertInstanceOf(ResumeException.class, new UnsupportedFileTypeException("a.xyz")));
    }

    @Test
    void resumeExceptionIsUnchecked() {
        assertInstanceOf(RuntimeException.class, new ResumeException("x"));
    }

    @Test
    void causeIsKept() {
        IOException io = new IOException("disk");
        ParsingException e = new ParsingException("wrap", io);
        assertSame(io, e.getCause());
        assertEquals("wrap", e.getMessage());
    }

    @Test
    void unsupportedMessageHasFileName() {
        assertTrue(new UnsupportedFileTypeException("a.xyz").getMessage().contains("a.xyz"));
    }

    @Test
    void parentCatchSeesChild() {
        boolean caught = false;
        try {
            throw new InvalidFileException("x");
        } catch (ResumeException e) {
            caught = true;
        }
        assertTrue(caught);
    }
}