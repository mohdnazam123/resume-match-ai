package com.jobfit_ai_backend.corejava.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class StopWordFilterTest {

    @Test
    void removesStopWords() {
        String[] input = {"experienced", "in", "java", "and", "spring"};
        assertArrayEquals(new String[]{"experienced", "java", "spring"}, StopWordFilter.filter(input));
    }

    @Test
    void onlyStopWordsGivesEmpty() {
        assertEquals(0, StopWordFilter.filter(new String[]{"the", "and", "is"}).length);
    }

    @Test
    void nullGivesEmpty() {
        assertEquals(0, StopWordFilter.filter(null).length);
    }

    @Test
    void keepsOrder() {
        String[] input = {"mysql", "with", "java"};
        assertArrayEquals(new String[]{"mysql", "java"}, StopWordFilter.filter(input));
    }
}