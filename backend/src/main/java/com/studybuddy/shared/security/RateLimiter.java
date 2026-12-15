package com.studybuddy.shared.security;

import java.time.Clock;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.studybuddy.shared.error.ApiException;
import org.springframework.stereotype.Component;

/**
 * Simple fixed-window rate limiter kept in memory. Good for one instance; when the API runs on
 * several instances, replace the map with Redis (LLD section 10). Callers don't change.
 */
@Component
public class RateLimiter {

    private static final int MAX_KEYS = 10_000;

    private final Clock clock;
    private final Map<String, Window> windows = new ConcurrentHashMap<>();

    public RateLimiter(Clock clock) {
        this.clock = clock;
    }

    /** Throws 429 RATE_LIMITED when {@code key} has made more than {@code limit} calls in {@code window}. */
    public void check(String bucket, String key, int limit, Duration window) {
        if (windows.size() > MAX_KEYS) {
            windows.clear(); // crude memory guard; fine for a single small instance
        }
        long now = clock.millis();
        Window w = windows.compute(bucket + ":" + key, (k, existing) ->
                existing == null || now - existing.startMillis >= window.toMillis()
                        ? new Window(now, 1)
                        : new Window(existing.startMillis, existing.count + 1));
        if (w.count > limit) {
            throw ApiException.tooManyRequests();
        }
    }

    private record Window(long startMillis, int count) {}
}
