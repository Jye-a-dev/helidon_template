package com.template.helidon.common.filter;

import io.helidon.http.HeaderName;
import io.helidon.http.HeaderNames;
import io.helidon.webserver.http.Filter;
import io.helidon.webserver.http.FilterChain;
import io.helidon.webserver.http.RoutingRequest;
import io.helidon.webserver.http.RoutingResponse;
import java.util.UUID;
import org.slf4j.MDC;

/**
 * Propagates or generates {@code X-Request-ID}, sets it on the response, and binds it to SLF4J MDC.
 */
public final class RequestIdFilter implements Filter {

    public static final HeaderName X_REQUEST_ID = HeaderNames.create("X-Request-ID");
    private static final String MDC_KEY = "requestId";

    @Override
    public void filter(FilterChain chain, RoutingRequest req, RoutingResponse res) {
        String requestId = req.headers()
                .first(X_REQUEST_ID)
                .filter(v -> !v.isBlank() && v.length() <= 128)
                .orElseGet(() -> UUID.randomUUID().toString());

        res.header(X_REQUEST_ID, requestId);
        MDC.put(MDC_KEY, requestId);
        try {
            chain.proceed();
        } finally {
            MDC.remove(MDC_KEY);
        }
    }
}
