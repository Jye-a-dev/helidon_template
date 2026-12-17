package com.template.helidon.modules.health;

import com.template.helidon.common.response.ApiResponse;
import com.template.helidon.config.EnvConfig;
import io.helidon.http.Status;
import io.helidon.webserver.http.HttpRules;
import io.helidon.webserver.http.HttpService;
import io.helidon.webserver.http.ServerRequest;
import io.helidon.webserver.http.ServerResponse;
import java.lang.management.ManagementFactory;

/**
 * Health check service reporting runtime status, uptime, Java version, and Virtual Thread usage.
 */
public final class HealthRoutes implements HttpService {

    private final EnvConfig envConfig;

    public HealthRoutes(EnvConfig envConfig) {
        this.envConfig = envConfig;
    }

    @Override
    public void routing(HttpRules rules) {
        rules.get("/", this::health);
    }

    private void health(ServerRequest req, ServerResponse res) {
        long uptimeMs = ManagementFactory.getRuntimeMXBean().getUptime();
        HealthPayload payload = new HealthPayload(
                "UP",
                envConfig.appEnv(),
                uptimeMs,
                System.getProperty("java.version"),
                Thread.currentThread().isVirtual());
        res.status(Status.OK_200).send(ApiResponse.ok(payload, "Service is healthy"));
    }

    /**
     * Health status payload.
     */
    public record HealthPayload(
            String status, String environment, long uptimeMs, String javaVersion, boolean virtualThread) {}
}
