package com.jobfit_ai_backend.corejava.util;

public class KeywordExtractor {

    public static String[] extract(String text) {
        String cleaned = TextCleaner.clean(text);
        String[] words = WordSplitter.split(cleaned);
        return StopWordFilter.filter(words);
    }
}