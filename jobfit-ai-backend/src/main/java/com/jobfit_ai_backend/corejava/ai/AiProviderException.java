package com.jobfit_ai_backend.corejava.ai;

import com.jobfit_ai_backend.corejava.exception.ResumeException;

public class AiProviderException extends ResumeException {

    public AiProviderException(String message) {
        super(message);
    }

    public AiProviderException(String message, Throwable cause) {
        super(message, cause);
    }
}