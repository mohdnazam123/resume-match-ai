package com.jobfit_ai_backend.corejava.util;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TextCleanerParameterizedTest {

    static Stream<Arguments> cleanCases() {
        return Stream.of(
                Arguments.of("  Java, Spring-Boot & MySQL!!  ", "java spring boot mysql"),
                Arguments.of("Hello   World", "hello world"),
                Arguments.of("C++ and C#", "c and c"),
                Arguments.of("Node.js", "node js"),
                Arguments.of("REST/API", "rest api"),
                Arguments.of("Spring_Boot", "spring boot"),
                Arguments.of("a\tb\nc", "a b c"));
    }

    @ParameterizedTest(name = "[{0}] -> [{1}]")
    @MethodSource("cleanCases")
    void cleansText(String input, String expected) {
        assertEquals(expected, TextCleaner.clean(input));
    }
}