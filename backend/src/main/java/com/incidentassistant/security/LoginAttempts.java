package com.incidentassistant.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Counts login attempts for each name and address. The address is part of it, so that nobody can lock another user out.
 * The count is only in memory: a restart clears it, and a second server would count for itself.
 */
class LoginAttempts {
    static final int MOST_ENTRIES = 10_000;
    static final Duration WAIT = Duration.ofMinutes(15);
    private static final int MOST_ATTEMPTS = 5;
    private static final int LONGEST_NAME = 100;

    private record Key(String name, String address) {}

    private record Attempts(int count, Instant last) {}

    private final Clock clock;
    /** The oldest entry leaves first when invented names fill the map. */
    private final Map<Key, Attempts> byKey = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Key, Attempts> eldest) {
            return size() > MOST_ENTRIES;
        }
    };

    LoginAttempts(Clock clock) {
        this.clock = clock;
    }

    /** Counts before the password is checked. Otherwise many attempts at the same moment would all pass. */
    synchronized boolean allow(String name, String address) {
        Key key = key(name, address);
        Instant now = clock.instant();
        Attempts before = byKey.get(key);
        if (before == null || !now.isBefore(before.last().plus(WAIT))) before = new Attempts(0, now);
        if (before.count() >= MOST_ATTEMPTS) return false;
        byKey.put(key, new Attempts(before.count() + 1, now));
        return true;
    }

    synchronized void succeeded(String name, String address) {
        byKey.remove(key(name, address));
    }

    synchronized int size() {
        return byKey.size();
    }

    /** "TEAM" and "team" are the same user. */
    private static Key key(String name, String address) {
        String clean = name == null ? "" : name.strip().toLowerCase(Locale.ROOT);
        return new Key(clean.substring(0, Math.min(clean.length(), LONGEST_NAME)), address);
    }
}
