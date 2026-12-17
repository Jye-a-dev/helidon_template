package com.template.helidon.common.filter;

import io.helidon.webserver.http.Filter;
import io.helidon.webserver.http.FilterChain;
import io.helidon.webserver.http.RoutingRequest;
import io.helidon.webserver.http.RoutingResponse;

/**
 * Adds baseline HTTP security response headers.
 */
public final class SecurityHeadersFilter implements Filter {

    private final String swaggerPath;

    public SecurityHeadersFilter(String swaggerPath) {
        this.swaggerPath = swaggerPath;
    }

    @Override
    public void filter(FilterChain chain, RoutingRequest req, RoutingResponse res) {
        res.header("X-Content-Type-Options", "nosniff");
        res.header("X-Frame-Options", "DENY");
        res.header("Referrer-Policy", "no-referrer");
        res.header("X-XSS-Protection", "0");
        res.header("Permissions-Policy", "geolocation=(), microphone=(), camera=()");

        String path = req.path().path();
        if (!path.startsWith(swaggerPath)) {
            res.header("Cache-Control", "no-store");
        }
        chain.proceed();
    }
}
