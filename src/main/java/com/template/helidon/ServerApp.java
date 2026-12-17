package com.template.helidon;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.template.helidon.common.exception.GlobalErrorHandler;
import com.template.helidon.common.filter.RateLimitFilter;
import com.template.helidon.common.filter.RequestIdFilter;
import com.template.helidon.common.filter.RequestLoggingFilter;
import com.template.helidon.common.filter.SecurityHeadersFilter;
import com.template.helidon.common.openapi.OpenApiJsonHandler;
import com.template.helidon.config.EnvConfig;
import com.template.helidon.modules.example.controllers.ExampleController;
import com.template.helidon.modules.example.services.ExampleService;
import com.template.helidon.modules.health.HealthRoutes;
import io.helidon.http.media.jackson.JacksonSupport;
import io.helidon.integrations.openapi.ui.OpenApiUi;
import io.helidon.openapi.OpenApiFeature;
import io.helidon.webserver.WebServer;
import io.helidon.webserver.cors.CorsFeature;
import io.helidon.webserver.http.HttpRouting;
import java.time.Duration;
import java.util.List;
import java.util.Set;

/**
 * Assembles the Helidon SE 4 {@link WebServer} with Virtual Threads, security filters,
 * CORS, OpenAPI 3.0.3, Swagger UI, global error handling, and feature routes.
 */
public final class ServerApp {

    private ServerApp() {}

    /**
     * Builds a configured {@link WebServer} instance without starting it.
     */
    public static WebServer buildServer(EnvConfig envConfig) {
        ObjectMapper objectMapper = createObjectMapper();
        ExampleService exampleService = new ExampleService();
        OpenApiJsonHandler openApiJsonHandler = new OpenApiJsonHandler();

        OpenApiFeature openApiFeature = OpenApiFeature.builder()
                .webContext("/openapi")
                .staticFile("META-INF/openapi.yaml")
                .addService(
                        OpenApiUi.builder().webContext(envConfig.swaggerPath()).build())
                .build();

        CorsFeature corsFeature = buildCorsFeature(envConfig.corsOrigins());

        return WebServer.builder()
                .host("0.0.0.0")
                .port(envConfig.port())
                .mediaContext(media -> media.addMediaSupport(JacksonSupport.create(objectMapper)))
                .addFeature(corsFeature)
                .addFeature(openApiFeature)
                .routing(routing -> configureRouting(routing, envConfig, exampleService, openApiJsonHandler))
                .build();
    }

    private static void configureRouting(
            HttpRouting.Builder routing,
            EnvConfig envConfig,
            ExampleService exampleService,
            OpenApiJsonHandler openApiJsonHandler) {

        String apiPrefix = envConfig.apiPrefix();

        routing.addFilter(new RequestIdFilter())
                .addFilter(new RequestLoggingFilter())
                .addFilter(new SecurityHeadersFilter(envConfig.swaggerPath()))
                .addFilter(new RateLimitFilter(envConfig.rateLimitMax(), envConfig.rateLimitWindowMs()))
                .error(Throwable.class, new GlobalErrorHandler())
                .get("/docs-json", openApiJsonHandler)
                .get("/openapi.json", openApiJsonHandler)
                .register(apiPrefix + "/health", new HealthRoutes(envConfig))
                .register(apiPrefix + "/examples", new ExampleController(exampleService));
    }

    private static CorsFeature buildCorsFeature(List<String> origins) {
        return CorsFeature.create(cors -> cors.addPath(path -> {
            path.pathPattern("/**")
                    .exposeHeaders(
                            Set.of("X-Request-ID", "X-RateLimit-Limit", "X-RateLimit-Remaining", "X-RateLimit-Reset"))
                    .maxAge(Duration.ofHours(1));
            if (origins.contains("*")) {
                path.allowOrigins(Set.of("*")).allowMethods(Set.of("*")).allowHeaders(Set.of("*"));
            } else {
                path.allowOrigins(Set.copyOf(origins))
                        .allowMethods(Set.of("GET", "POST", "PATCH", "PUT", "DELETE", "OPTIONS"))
                        .allowHeaders(Set.of("Authorization", "Content-Type", "X-Request-ID"));
            }
        }));
    }

    private static ObjectMapper createObjectMapper() {
        return new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }
}
