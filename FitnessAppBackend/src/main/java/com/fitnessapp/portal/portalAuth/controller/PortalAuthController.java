package com.fitnessapp.portal.portalAuth.controller;

import com.fitnessapp.portal.portalAuth.model.dto.request.LoginRequestDto;
import com.fitnessapp.portal.portalAuth.model.dto.request.SetupRequestDto;
import com.fitnessapp.portal.portalAuth.service.PortalAuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import static com.fitnessapp.utils.portalUtil.PortalEndpoint.PORTAL_AUTH_ENDPOINT;
import com.fitnessapp.portal.portalAuth.PortalLoginException;
import java.time.Instant;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(PORTAL_AUTH_ENDPOINT)
public class PortalAuthController {

    private static final String REFRESH_COOKIE = "portalRefreshToken";
    private static final String COOKIE_PATH = "/api/portal/auth";

    private final PortalAuthService auth;

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @Valid @RequestBody LoginRequestDto request,
            HttpServletRequest servletRequest,
            HttpServletResponse response
    ) {
        log.info("REST request to log in portal user: [{}]", request.email());
        Map<String, Object> session = auth.login(request.email(), request.password(), servletRequest.getRemoteAddr());
        log.info("User [{}] authenticated successfully", request.email());
        return sessionResponse(session, response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<Map<String, Object>> refresh(
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        log.debug("REST request to refresh portal session");
        String rawRefreshToken = readRefreshCookie(request);
        Map<String, Object> session = auth.refresh(rawRefreshToken);
        log.debug("Portal session refreshed successfully");
        return sessionResponse(session, response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        log.info("REST request to sign out from portal");
        String rawRefreshToken = readRefreshCookie(request);
        auth.logout(rawRefreshToken);

        response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie("", 0).toString());
        log.info("Portal session terminated and refresh cookie cleared");
        return ResponseEntity.ok(Map.of("message", "Signed out successfully."));
    }

    @PostMapping("/setup")
    public ResponseEntity<Map<String, String>> setup(@Valid @RequestBody SetupRequestDto request) {
        log.info("REST request to set portal password using setup token");
        auth.completeSetup(request.token(), request.password());
        log.info("Password setup completed successfully");
        return ResponseEntity.ok(Map.of("message", "Password set. You can now sign in."));
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> me(Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            log.warn("Unauthenticated request to /me endpoint");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String email = authentication.getName();
        String role = authentication.getAuthorities().stream()
                .findFirst()
                .map(GrantedAuthority::getAuthority)
                .map(a -> a.replace("ROLE_", ""))
                .orElse("UNKNOWN");

        log.trace("Identity fetched for user: [{}], role: [{}]", email, role);
        return ResponseEntity.ok(Map.of("email", email, "role", role));
    }

    private ResponseEntity<Map<String, Object>> sessionResponse(
            Map<String, Object> session,
            HttpServletResponse response
    ) {
        Map<String, Object> body = new LinkedHashMap<>(session);
        Object refresh = body.remove("_refreshToken");

        String refreshTokenValue = refresh instanceof String ? (String) refresh : "";
        response.addHeader(
                HttpHeaders.SET_COOKIE,
                refreshCookie(refreshTokenValue, PortalAuthService.REFRESH_TOKEN_TTL_SECONDS).toString()
        );

        return ResponseEntity.ok(body);
    }

    private String readRefreshCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null || cookies.length == 0) {
            log.trace("No cookies found on request");
            return null;
        }

        return Arrays.stream(cookies)
                .filter(c -> REFRESH_COOKIE.equals(c.getName()))
                .map(Cookie::getValue)
                .findFirst()
                .orElse(null);
    }

    private ResponseCookie refreshCookie(String value, long maxAgeSeconds) {
        boolean secure = Boolean.parseBoolean(
                System.getProperty("portal.auth.cookie-secure",
                        System.getenv().getOrDefault("PORTAL_AUTH_COOKIE_SECURE", "false"))
        );

        return ResponseCookie.from(REFRESH_COOKIE, value)
                .httpOnly(true)
                .secure(secure)
                .sameSite("Strict")
                .path(COOKIE_PATH)
                .maxAge(maxAgeSeconds)
                .build();
    }
    @ExceptionHandler(PortalLoginException.class)
    public ResponseEntity<Map<String, Object>> handleLoginException(
            PortalLoginException ex,
            HttpServletRequest request
    ) {

        Map<String, Object> body = new LinkedHashMap<>();

        body.put("status", ex.getStatusCode().value());
        body.put("code", ex.getCode());
        body.put("message", ex.getReason());
        body.put("remainingAttempts", ex.getRemainingAttempts());
        body.put("retryAfterSeconds", ex.getRetryAfterSeconds());
        body.put("path", request.getRequestURI());
        body.put("timestamp", Instant.now());

        HttpHeaders headers = new HttpHeaders();

        if (ex.getRetryAfterSeconds() > 0) {

            headers.set(
                    HttpHeaders.RETRY_AFTER,
                    String.valueOf(ex.getRetryAfterSeconds())
            );
        }

        return ResponseEntity
                .status(ex.getStatusCode())
                .headers(headers)
                .body(body);
    }
}