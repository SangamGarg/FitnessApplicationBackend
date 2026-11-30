
package com.fitnessapp.portal.portalAuth;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Getter
public class PortalLoginException extends ResponseStatusException {

    private final String code;
    private final Integer remainingAttempts;
    private final long retryAfterSeconds;

    public PortalLoginException(
            HttpStatus status,
            String code,
            String message,
            Integer remainingAttempts,
            long retryAfterSeconds
    ) {
        super(status, message);

        this.code = code;
        this.remainingAttempts = remainingAttempts;
        this.retryAfterSeconds = retryAfterSeconds;
    }
}
