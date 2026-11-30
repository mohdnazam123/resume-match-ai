package com.jobfit_ai_backend.corejava.util;

public class StopWordFilter {

    private static final String[] STOP_WORDS = {
            "the", "and", "is", "a", "an", "of", "to", "in", "with", "for", "on", "at", "by", "or"
    };

    public static String[] filter(String[] words) {
        if (words == null || words.length == 0) {
            return new String[0];
        }

        String[] temp = new String[words.length];
        int count = 0;

        for (int i = 0; i < words.length; i++) {
            if (!isStopWord(words[i])) {
                temp[count] = words[i];
                count++;
            }
        }

        String[] result = new String[count];
        for (int i = 0; i < count; i++) {
            result[i] = temp[i];
        }
        return result;
    }

    private static boolean isStopWord(String word) {
        for (int i = 0; i < STOP_WORDS.length; i++) {
            if (STOP_WORDS[i].equals(word)) {
                return true;
            }
        }
        return false;
    }
}