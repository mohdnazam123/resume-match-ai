package com.jobfit_ai_backend.corejava.exception;

public class ParsingException extends ResumeException {

    public ParsingException(String message) {
        super(message);
    }

    public ParsingException(String message, Throwable cause) {
        super(message, cause);
    }
}