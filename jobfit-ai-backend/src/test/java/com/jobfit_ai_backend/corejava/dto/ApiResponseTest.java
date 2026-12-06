package com.jobfit_ai_backend.corejava.dto;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApiResponseTest {

    @Test
    void okHoldsData() {
        ApiResponse<String> response = ApiResponse.ok("hello");
        assertAll(
                () -> assertTrue(response.isSuccess()),
                () -> assertEquals("OK", response.getMessage()),
                () -> assertEquals("hello", response.getData()));
    }

    @Test
    void failHasMessageAndNoData() {
        ApiResponse<String> response = ApiResponse.fail("file khali hai");
        assertAll(
                () -> assertFalse(response.isSuccess()),
                () -> assertEquals("file khali hai", response.getMessage()),
                () -> assertNull(response.getData()));
    }

    @Test
    void worksWithDifferentTypes() {
        ApiResponse<Integer> number = ApiResponse.ok(42);
        ApiResponse<List<String>> list = ApiResponse.ok(List.of("a"));
        assertEquals(42, number.getData().intValue());
        assertEquals(1, list.getData().size());
    }
}