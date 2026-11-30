
package com.fitnessapp.portal.portalAuth.tokenJwt;

import com.fitnessapp.portal.portalAuth.PortalLoginException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@Component
public class PortalLoginRateLimiter {

    private static final int MAX_TRACKED_KEYS = 10_000;

    private final int maxAttempts;
    private final Duration attemptWindow;
    private final Duration lockDuration;
    private final Clock clock;

    private final Map<String, AttemptWindow> attempts =
            new LinkedHashMap<>(16, 0.75f, true);

    @Autowired
    public PortalLoginRateLimiter(
            @Value("${portal.auth.login.max-attempts:5}")
            int maxAttempts,

            @Value("${portal.auth.login.attempt-window-seconds:900}")
            long attemptWindowSeconds,

            @Value("${portal.auth.login.lock-duration-seconds:900}")
            long lockDurationSeconds
    ) {
        this(
                Clock.systemUTC(),
                maxAttempts,
                Duration.ofSeconds(attemptWindowSeconds),
                Duration.ofSeconds(lockDurationSeconds)
        );
    }

    PortalLoginRateLimiter(
            Clock clock,
            int maxAttempts,
            Duration attemptWindow,
            Duration lockDuration
    ) {

        if (maxAttempts <= 0 ||
                attemptWindow.isZero() ||
                attemptWindow.isNegative() ||
                lockDuration.isZero() ||
                lockDuration.isNegative()) {

            throw new IllegalArgumentException(
                    "Invalid portal login rate limit configuration"
            );
        }

        this.clock = clock;
        this.maxAttempts = maxAttempts;
        this.attemptWindow = attemptWindow;
        this.lockDuration = lockDuration;
    }

    public synchronized void assertAllowed(String key) {

        AttemptWindow window = attempts.get(key);

        if (window == null) {
            return;
        }

        Instant now = clock.instant();

        if (isExpired(window, now)) {
            attempts.remove(key);
            return;
        }

        if (window.lockedUntil != null &&
                window.lockedUntil.isAfter(now)) {

            long retryAfterSeconds =
                    remainingSeconds(window.lockedUntil, now);

            log.warn(
                    "Portal login rate limited: retryAfterSeconds={}",
                    retryAfterSeconds
            );

            throw new PortalLoginException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "LOGIN_ATTEMPTS_EXCEEDED",
                    "Too many failed login attempts. Please try again later.",
                    0,
                    retryAfterSeconds
            );
        }
    }

    public synchronized void recordFailure(String key) {

        Instant now = clock.instant();

        AttemptWindow window = attempts.get(key);

        if (window == null || isExpired(window, now)) {

            ensureCapacity(now);

            window = new AttemptWindow(now);

            attempts.put(key, window);
        }

        // Do not extend an existing lock.
        if (window.lockedUntil != null &&
                window.lockedUntil.isAfter(now)) {
            return;
        }

        window.failures++;

        if (window.failures >= maxAttempts) {

            window.lockedUntil = now.plus(lockDuration);

            log.warn(
                    "Portal login rate limit reached: lockedUntil={}",
                    window.lockedUntil
            );
        }
    }

    public synchronized void recordSuccess(String key) {
        attempts.remove(key);
    }

    public synchronized int getRemainingAttempts(String key) {

        AttemptWindow window = attempts.get(key);

        if (window == null) {
            return maxAttempts;
        }

        if (isExpired(window, clock.instant())) {
            attempts.remove(key);
            return maxAttempts;
        }

        return Math.max(0, maxAttempts - window.failures);
    }

    public synchronized long getRemainingLockSeconds(String key) {

        AttemptWindow window = attempts.get(key);

        if (window == null || window.lockedUntil == null) {
            return 0;
        }

        return remainingSeconds(
                window.lockedUntil,
                clock.instant()
        );
    }

    public synchronized void resetAccountAttempts(
            String accountKey
    ) {

        String prefix = accountKey + ":";

        attempts.keySet().removeIf(
                key -> key.startsWith(prefix)
        );
    }

    private boolean isExpired(
            AttemptWindow window,
            Instant now
    ) {

        if (window.lockedUntil != null) {
            return !window.lockedUntil.isAfter(now);
        }

        return !window.startedAt
                .plus(attemptWindow)
                .isAfter(now);
    }

    private long remainingSeconds(
            Instant expiry,
            Instant now
    ) {

        if (!expiry.isAfter(now)) {
            return 0;
        }

        Duration remaining = Duration.between(now, expiry);

        return remaining.getSeconds()
                + (remaining.getNano() > 0 ? 1 : 0);
    }

    private void ensureCapacity(Instant now) {

        Iterator<Map.Entry<String, AttemptWindow>> iterator =
                attempts.entrySet().iterator();

        while (iterator.hasNext()) {

            AttemptWindow window = iterator.next().getValue();

            if (isExpired(window, now)) {
                iterator.remove();
            }
        }

        if (attempts.size() >= MAX_TRACKED_KEYS) {

            attempts.remove(
                    attempts.keySet().iterator().next()
            );
        }
    }

    private static final class AttemptWindow {

        private final Instant startedAt;

        private int failures;

        private Instant lockedUntil;

        private AttemptWindow(Instant startedAt) {
            this.startedAt = startedAt;
        }
    }
}
