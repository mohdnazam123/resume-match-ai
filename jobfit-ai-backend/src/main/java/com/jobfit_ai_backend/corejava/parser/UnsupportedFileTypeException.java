package com.jobfit_ai_backend.corejava.parser;

public class UnsupportedFileTypeException extends RuntimeException {

    public UnsupportedFileTypeException(String fileName) {
        super("Is file type ka parser nahi hai: " + fileName);
    }
}