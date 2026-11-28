package com.fitnessapp.utils.portalUtil;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
public final class PortalCurrentUser {

    private static final String ANONYMOUS_USER = "anonymousUser";

    private PortalCurrentUser() {
        // Prevent instantiation
    }

    public static String getUserEmail() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null
                || ANONYMOUS_USER.equals(authentication.getName())) {

            log.warn("Unauthorized access attempt without valid authentication principal");

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }

        return authentication.getName();
    }

    public static boolean isAuthenticated() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return authentication != null
                && authentication.isAuthenticated()
                && authentication.getName() != null
                && !ANONYMOUS_USER.equals(authentication.getName());
    }
}


