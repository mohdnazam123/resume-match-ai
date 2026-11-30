package com.jobfit_ai_backend.corejava.util;

public class WordSplitter {
    public static String[] split(String cleanedText) {
        if(cleanedText == null || cleanedText.isBlank()){
            return new String[0];
        }
        return cleanedText.split(" ");

    }

    }

