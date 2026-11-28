package com.fitnessapp.portal.healthOverview;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

import static com.fitnessapp.utils.portalUtil.PortalEndpoint.PORTAL_OVERVIEW_ENDPOINT;

@Component
@RequiredArgsConstructor
public class ApiLatencyFilter extends OncePerRequestFilter {
    private static final String HEALTH_PATH = PORTAL_OVERVIEW_ENDPOINT;
    private final ApiLatencyMetrics metrics;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return request.getRequestURI().startsWith(HEALTH_PATH);
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        long startedAt = System.nanoTime();
        try {
            filterChain.doFilter(request, response);
        } finally {
            metrics.record(System.nanoTime() - startedAt);
        }
    }
}
