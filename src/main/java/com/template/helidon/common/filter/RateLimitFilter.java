package com.template.helidon.common.filter;

import com.template.helidon.common.response.ApiResponse;
import io.helidon.http.HeaderNames;
import io.helidon.http.Status;
import io.helidon.webserver.http.Filter;
import io.helidon.webserver.http.FilterChain;
import io.helidon.webserver.http.RoutingRequest;
import io.helidon.webserver.http.RoutingResponse;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory sliding-window per-IP rate limiter filter.
 */
public final class RateLimitFilter implements Filter {

    private final int maxRequests;
    private final long windowMs;
    private final ConcurrentHashMap<String, Deque<Long>> buckets = new ConcurrentHashMap<>();

    public RateLimitFilter(int maxRequests, long windowMs) {
        this.maxRequests = maxRequests;
        this.windowMs = windowMs;
    }

    @Override
    public void filter(FilterChain chain, RoutingRequest req, RoutingResponse res) {
        String clientIp = resolveClientIp(req);
        long now = System.currentTimeMillis();
        long cutoff = now - windowMs;

        Deque<Long> timestamps = buckets.computeIfAbsent(clientIp, ignored -> new ArrayDeque<>());
        boolean allowed;
        int remaining;
        long resetSeconds;

        synchronized (timestamps) {
            while (!timestamps.isEmpty() && timestamps.peekFirst() <= cutoff) {
                timestamps.pollFirst();
            }
            if (timestamps.size() < maxRequests) {
                timestamps.addLast(now);
                allowed = true;
                remaining = Math.max(0, maxRequests - timestamps.size());
            } else {
                allowed = false;
                remaining = 0;
            }
            long oldest = timestamps.isEmpty() ? now : timestamps.peekFirst();
            resetSeconds = Math.max(1L, ((oldest + windowMs) - now + 999L) / 1000L);
        }

        res.header("X-RateLimit-Limit", String.valueOf(maxRequests));
        res.header("X-RateLimit-Remaining", String.valueOf(remaining));
        res.header("X-RateLimit-Reset", String.valueOf(resetSeconds));

        if (!allowed) {
            res.status(Status.TOO_MANY_REQUESTS_429).send(ApiResponse.error("Rate limit exceeded. Try again later."));
            return;
        }

        chain.proceed();
    }

    private String resolveClientIp(RoutingRequest req) {
        return req.headers()
                .first(HeaderNames.X_FORWARDED_FOR)
                .map(raw -> raw.split(",")[0].trim())
                .filter(ip -> !ip.isBlank())
                .orElseGet(() -> req.remotePeer().host());
    }
}
