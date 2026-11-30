package com.jobfit_ai_backend.corejava.util;

public class TextCleaner {

    // Method 1: sirf text leta hai (numbers rakhta hai)
    public static String clean(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        return text.toLowerCase()
                .replaceAll("[^a-z0-9\\s]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    // Method 2 (overloaded): text + keepNumbers
    public static String clean(String text, boolean keepNumbers) {
        if (text == null || text.isBlank()) {
            return "";
        }
        String pattern = keepNumbers ? "[^a-z0-9\\s]" : "[^a-z\\s]";
        return text.toLowerCase()
                .replaceAll(pattern, " ")
                .replaceAll("\\s+", " ")
                .trim();
    }
}