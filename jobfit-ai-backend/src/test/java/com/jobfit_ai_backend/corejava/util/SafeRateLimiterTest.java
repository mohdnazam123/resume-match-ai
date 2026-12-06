package com.jobfit_ai_backend.corejava.util;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SafeRateLimiterTest {

    @Test
    void sequentialCallsStopAtLimit() {
        SafeRateLimiter limiter = new SafeRateLimiter(2);
        assertTrue(limiter.allow());
        assertTrue(limiter.allow());
        assertFalse(limiter.allow());
        assertEquals(0, limiter.remaining());
    }

    @Test
    void remainingGoesDown() {
        SafeRateLimiter limiter = new SafeRateLimiter(3);
        assertEquals(3, limiter.remaining());
        limiter.allow();
        assertEquals(2, limiter.remaining());
    }

    @Test
    void zeroLimitIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new SafeRateLimiter(0));
    }

    @RepeatedTest(5)
    @Timeout(10)
    void fiftyThreadsOnlyFiveGetThrough() throws Exception {
        SafeRateLimiter limiter = new SafeRateLimiter(5);
        AtomicInteger allowed = new AtomicInteger();

        ConcurrencyTestSupport.runConcurrently(50, () -> {
            if (limiter.allow()) {
                allowed.incrementAndGet();
            }
        });

        assertEquals(5, allowed.get());
        assertEquals(0, limiter.remaining());
    }
}