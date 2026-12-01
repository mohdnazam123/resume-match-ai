package com.jobfit_ai_backend.corejava.parser;

import com.jobfit_ai_backend.corejava.exception.ResumeException;

public class UnsupportedFileTypeException extends ResumeException {

    public UnsupportedFileTypeException(String fileName) {
        super("Is file type ka parser nahi hai: " + fileName);
    }
}