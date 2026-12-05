package com.jobfit_ai_backend.corejava.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TextCleanerTest {

    @Test
    @DisplayName("punctuation hatata hai aur lowercase karta hai")
    void cleansPunctuationAndCase() {
        // Arrange
        String input = "  Java, Spring-Boot & MySQL!!  ";

        // Act
        String result = TextCleaner.clean(input);

        // Assert
        assertEquals("java spring boot mysql", result);
    }

    @Test
    @DisplayName("null par khali string")
    void nullGivesEmptyString() {
        assertEquals("", TextCleaner.clean(null));
    }

    @Test
    @DisplayName("sirf spaces par khali string")
    void blankGivesEmptyString() {
        assertEquals("", TextCleaner.clean("     "));
    }

    @Test
    @DisplayName("keepNumbers true: digits bachte hain")
    void keepNumbersTrueKeepsDigits() {
        assertEquals("java 17", TextCleaner.clean("Java 17", true));
    }

    @Test
    @DisplayName("keepNumbers false: digits hat jaate hain")
    void keepNumbersFalseRemovesDigits() {
        assertEquals("java", TextCleaner.clean("Java 17", false));
    }

    @Test
    @DisplayName("known limitation: Node.js ka dot hat jata hai")
    void knownLimitationNodeJs() {
        assertEquals("node js", TextCleaner.clean("Node.js"));
    }
}