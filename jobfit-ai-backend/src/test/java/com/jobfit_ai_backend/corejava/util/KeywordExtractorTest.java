package com.jobfit_ai_backend.corejava.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class KeywordExtractorTest {

    @Test
    void fullPipeline() {
        String[] result = KeywordExtractor.extract("Experienced in Java, Spring-Boot and MySQL with REST APIs");
        assertArrayEquals(
                new String[]{"experienced", "java", "spring", "boot", "mysql", "rest", "apis"},
                result);
    }

    @Test
    void nullGivesEmpty() {
        assertEquals(0, KeywordExtractor.extract(null).length);
    }

    @Test
    void onlyStopWordsGivesEmpty() {
        assertEquals(0, KeywordExtractor.extract("the and is").length);
    }
}