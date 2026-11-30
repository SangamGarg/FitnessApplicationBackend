
package com.fitnessapp.portal.portalAuth.service;

import com.fitnessapp.portal.portalAuth.model.entity.PortalAccountEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Slf4j
@Service
public class PortalLoginAttemptService {

    @Value("${portal.auth.login.max-attempts:5}")
    private int maxAttempts;

    @Value("${portal.auth.login.attempt-window-seconds:900}")
    private long attemptWindowSeconds;

    @Value("${portal.auth.login.lock-duration-seconds:900}")
    private long lockDurationSeconds;

    public boolean isLocked(PortalAccountEntity account) {

        Instant now = Instant.now();
        Instant lockedUntil = account.getLoginLockedUntil();

        if (lockedUntil != null) {

            if (lockedUntil.isAfter(now)) {
                return true;
            }

            resetAttempts(account);

            log.info(
                    "Portal login lock expired: accountId={}",
                    account.getId()
            );
        }

        Instant firstFailure = account.getFirstFailedLoginAt();

        if (firstFailure != null &&
                !firstFailure.plusSeconds(attemptWindowSeconds)
                        .isAfter(now)) {

            resetAttempts(account);
        }

        return false;
    }

    public void recordFailure(PortalAccountEntity account) {

        Instant now = Instant.now();

        if (account.getFirstFailedLoginAt() == null) {
            account.setFirstFailedLoginAt(now);
        }

        int failedAttempts = account.getFailedLoginAttempts() + 1;

        account.setFailedLoginAttempts(failedAttempts);

        log.warn(
                "Portal login failed: accountId={}, attempts={}/{}",
                account.getId(),
                failedAttempts,
                maxAttempts
        );

        if (failedAttempts >= maxAttempts) {

            Instant lockedUntil = now.plusSeconds(lockDurationSeconds);

            account.setLoginLockedUntil(lockedUntil);

            log.warn(
                    "Portal account temporarily locked: accountId={}, lockedUntil={}",
                    account.getId(),
                    lockedUntil
            );
        }
    }

    public void resetAttempts(PortalAccountEntity account) {

        account.setFailedLoginAttempts(0);
        account.setFirstFailedLoginAt(null);
        account.setLoginLockedUntil(null);
    }

    public int getRemainingAttempts(PortalAccountEntity account) {

        return Math.max(
                0,
                maxAttempts - account.getFailedLoginAttempts()
        );
    }

    public long getRemainingLockSeconds(PortalAccountEntity account) {

        Instant lockedUntil = account.getLoginLockedUntil();

        if (lockedUntil == null) {
            return 0;
        }

        long millis = Duration.between(
                Instant.now(),
                lockedUntil
        ).toMillis();

        return millis <= 0 ? 0 : (millis + 999) / 1000;
    }
}
