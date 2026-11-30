package com.jobfit_ai_backend.corejava.util;
public class KeywordCounter {

    public static int count(String[] keywords, String target) {
        if (keywords == null || target == null) {
            return 0;
        }

        int counter = 0;

        for (int i = 0; i < keywords.length; i++) {
            if (keywords[i] != null && keywords[i].equals(target)) {
                counter++;
            }
        }

        return counter;
    }
}