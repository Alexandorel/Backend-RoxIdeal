package com.roxideal.backend.user;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LoginAttemptsTest {

    static class TestClock extends Clock {
        Instant now = Instant.parse("2026-01-01T10:00:00Z");

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }

    TestClock clock = new TestClock();
    LoginAttempts attempts = new LoginAttempts(clock);

    void attemptFiveTimes(String email) {
        for (int i = 0; i < 5; i++) {
            assertDoesNotThrow(() -> attempts.attempt(email));
        }
    }

    @Test
    void sixthAttempt_isBlocked_withSecondsUntilWindowEnds() {
        attemptFiveTimes("ana@mail.com");
        clock.now = clock.now.plus(Duration.ofMinutes(5));

        TooManyLoginAttemptsException ex = assertThrows(TooManyLoginAttemptsException.class,
                () -> attempts.attempt("ana@mail.com"));
        assertEquals(10 * 60, ex.getRetryAfterSeconds());
    }

    @Test
    void afterWindow_attemptsAreAllowedAgain() {
        attemptFiveTimes("ana@mail.com");
        clock.now = clock.now.plus(Duration.ofMinutes(15));

        assertDoesNotThrow(() -> attempts.attempt("ana@mail.com"));
    }

    @Test
    void reset_clearsCounter() {
        attemptFiveTimes("ana@mail.com");
        attempts.reset("ana@mail.com");

        attemptFiveTimes("ana@mail.com");
    }

    @Test
    void otherEmail_isNotAffected() {
        attemptFiveTimes("ana@mail.com");

        assertDoesNotThrow(() -> attempts.attempt("ion@mail.com"));
    }
}
