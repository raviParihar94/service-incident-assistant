package com.incidentassistant.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class LoginAttemptsTest {
    private Instant now = Instant.parse("2026-12-01T10:00:00Z");
    private final LoginAttempts attempts = new LoginAttempts(new Clock() {
        @Override
        public Instant instant() {
            return now;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }
    });

    private int allowed(int times) {
        return (int) IntStream.range(0, times)
                .filter(i -> attempts.allow("dealer", "a"))
                .count();
    }

    @Test
    void theLockEndsFifteenMinutesAfterTheLastAllowedAttempt() {
        assertThat(allowed(5)).isEqualTo(5);
        now = now.plus(Duration.ofMinutes(14));
        assertThat(allowed(3)).isZero();
        now = now.plus(Duration.ofMinutes(1));
        assertThat(allowed(6)).isEqualTo(5);
    }

    @Test
    void manyAttemptsAtTheSameMomentDoNotGetAroundTheLimit() throws InterruptedException {
        var allowed = new AtomicInteger();
        var threads = IntStream.range(0, 100)
                .mapToObj(i -> Thread.startVirtualThread(() -> {
                    if (attempts.allow("dealer", "a")) allowed.incrementAndGet();
                }))
                .toList();
        for (Thread thread : threads) thread.join();
        assertThat(allowed.get()).isEqualTo(5);
    }

    @Test
    void inventedNamesCannotFillTheMemory() {
        for (int i = 0; i < LoginAttempts.MOST_ENTRIES + 500; i++) attempts.allow("name" + i, "a");
        assertThat(attempts.size()).isEqualTo(LoginAttempts.MOST_ENTRIES);
    }
}
