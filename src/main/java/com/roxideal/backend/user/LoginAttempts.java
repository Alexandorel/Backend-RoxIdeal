package com.roxideal.backend.user;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class LoginAttempts {

    static final int MAX_ATTEMPTS = 5;
    static final Duration WINDOW = Duration.ofMinutes(15);

    private record Entry(int attempts, Instant windowStart) {

        boolean expired(Instant now) {
            return !now.isBefore(windowStart.plus(WINDOW));
        }
    }

    private final Map<String, Entry> entries = new ConcurrentHashMap<>();
    private final Clock clock;

    public LoginAttempts() {
        this(Clock.systemUTC());
    }

    LoginAttempts(Clock clock) {
        this.clock = clock;
    }

    public void attempt(String email) {
        Instant now = clock.instant();
        entries.values().removeIf(entry -> entry.expired(now));
        // count before checking password
        Entry entry = entries.compute(email, (key, old) ->
                old == null ? new Entry(1, now) : new Entry(old.attempts() + 1, old.windowStart()));
        if (entry.attempts() > MAX_ATTEMPTS) {
            long millisLeft = Duration.between(now, entry.windowStart().plus(WINDOW)).toMillis();
            throw new TooManyLoginAttemptsException((millisLeft + 999) / 1000);
        }
    }

    public void reset(String email) {
        entries.remove(email);
    }
}
