package com.jobfit_ai_backend.corejava.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class WordSplitterTest {

    @Test
    void splitsOnSpaces() {
        String[] result = WordSplitter.split("java spring boot mysql");
        assertArrayEquals(new String[]{"java", "spring", "boot", "mysql"}, result);
    }

    @Test
    void emptyGivesEmptyArray() {
        assertEquals(0, WordSplitter.split("").length);
    }

    @Test
    void nullGivesEmptyArray() {
        assertEquals(0, WordSplitter.split(null).length);
    }

    @Test
    void blankGivesEmptyArray() {
        assertEquals(0, WordSplitter.split("   ").length);
    }
}