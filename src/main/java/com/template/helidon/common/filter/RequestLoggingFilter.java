package com.template.helidon.common.filter;

import io.helidon.webserver.http.Filter;
import io.helidon.webserver.http.FilterChain;
import io.helidon.webserver.http.RoutingRequest;
import io.helidon.webserver.http.RoutingResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Logs each HTTP request with method, path, status code, and latency in milliseconds.
 */
public final class RequestLoggingFilter implements Filter {

    private static final Logger LOG = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    public void filter(FilterChain chain, RoutingRequest req, RoutingResponse res) {
        long startNanos = System.nanoTime();
        try {
            chain.proceed();
        } finally {
            long durationMs = (System.nanoTime() - startNanos) / 1_000_000L;
            int statusCode = res.status() != null ? res.status().code() : 200;
            LOG.info(
                    "HTTP {} {} -> {} ({}ms)",
                    req.prologue().method().text(),
                    req.path().path(),
                    statusCode,
                    durationMs);
        }
    }
}
