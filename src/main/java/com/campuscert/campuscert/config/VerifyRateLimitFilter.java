package com.campuscert.campuscert.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

// Allows at most 20 certificate verifications per minute from one address
@Component
public class VerifyRateLimitFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(VerifyRateLimitFilter.class);

    private static final int LIMIT = 20;
    private static final long WINDOW_MS = 60_000;   // 1 minute

    // One counter per visitor address: when their minute started + how many requests so far
    private record Window(long startedAt, AtomicInteger count) {}

    private final Map<String, Window> windows = new ConcurrentHashMap<>();

    // Only check GET /verify/{code}. Every other page skips this filter
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !("GET".equals(request.getMethod()) && request.getRequestURI().startsWith("/verify/"));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String visitor = request.getRemoteAddr();
        long now = System.currentTimeMillis();

        // Start a new 1-minute window if there's none, or the old one has expired
        Window window = windows.compute(visitor, (key, old) ->
                (old == null || now - old.startedAt() >= WINDOW_MS)
                        ? new Window(now, new AtomicInteger())
                        : old);

        if (window.count().incrementAndGet() > LIMIT) {
            long secondsLeft = Math.max(1, (WINDOW_MS - (now - window.startedAt())) / 1000);
            log.warn("Rate limit hit on /verify ({} requests in a minute)", window.count().get());
            response.setHeader("Retry-After", String.valueOf(secondsLeft));
            response.sendError(429, "Too many verification requests");   // shows error/429.html
            return;   // stop here: the controller never runs
        }

        cleanUpIfLarge(now);
        chain.doFilter(request, response);   // allowed: continue to the controller
    }

    // Don't let the map grow forever: remove expired windows now and then
    private void cleanUpIfLarge(long now) {
        if (windows.size() > 10_000) {
            windows.entrySet().removeIf(e -> now - e.getValue().startedAt() >= WINDOW_MS);
        }
    }
}