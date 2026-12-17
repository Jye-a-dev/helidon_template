package com.template.helidon.config;

import io.github.cdimascio.dotenv.Dotenv;
import java.net.URI;
import java.util.List;
import java.util.Set;

/**
 * Fail-fast environment configuration loaded from process environment and {@code .env}.
 */
public record EnvConfig(
        String appEnv,
        int port,
        String appUrl,
        String apiPrefix,
        String swaggerPath,
        List<String> corsOrigins,
        int rateLimitMax,
        long rateLimitWindowMs) {

    private static final Set<String> ALLOWED_ENVS = Set.of("development", "test", "staging", "production");

    /**
     * Loads and validates application configuration, giving OS environment variables priority over {@code .env}.
     */
    public static EnvConfig load() {
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();

        String appEnv = requireNonBlank(read(dotenv, "APP_ENV", "development"), "APP_ENV");
        if (!ALLOWED_ENVS.contains(appEnv)) {
            throw new IllegalStateException("Invalid APP_ENV '%s'. Allowed: %s".formatted(appEnv, ALLOWED_ENVS));
        }

        int port = parsePositiveInt(read(dotenv, "PORT", "3000"), "PORT");
        if (port > 65535) {
            throw new IllegalStateException("PORT must be between 1 and 65535, got: " + port);
        }

        String appUrl = requireNonBlank(read(dotenv, "APP_URL", "http://localhost:" + port), "APP_URL");
        validateUri(appUrl, "APP_URL");

        String apiPrefix = normalizePath(read(dotenv, "API_PREFIX", "/api"), "API_PREFIX");
        String swaggerPath = normalizePath(read(dotenv, "SWAGGER_PATH", "/docs"), "SWAGGER_PATH");
        String corsOriginRaw = requireNonBlank(read(dotenv, "CORS_ORIGIN", "*"), "CORS_ORIGIN");
        List<String> corsOrigins = List.of(corsOriginRaw.split(",")).stream()
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        if (corsOrigins.isEmpty()) {
            throw new IllegalStateException("CORS_ORIGIN must contain at least one origin or '*'");
        }

        int rateLimitMax = parsePositiveInt(read(dotenv, "RATE_LIMIT_MAX", "100"), "RATE_LIMIT_MAX");
        long rateLimitWindowMs =
                parsePositiveLong(read(dotenv, "RATE_LIMIT_WINDOW_MS", "60000"), "RATE_LIMIT_WINDOW_MS");

        return new EnvConfig(
                appEnv, port, appUrl, apiPrefix, swaggerPath, corsOrigins, rateLimitMax, rateLimitWindowMs);
    }

    private static String read(Dotenv dotenv, String key, String defaultValue) {
        String sys = System.getenv(key);
        if (sys != null && !sys.isBlank()) {
            return sys.trim();
        }
        String fileVal = dotenv.get(key);
        if (fileVal != null && !fileVal.isBlank()) {
            return fileVal.trim();
        }
        return defaultValue;
    }

    private static String requireNonBlank(String value, String key) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required environment variable: " + key);
        }
        return value;
    }

    private static int parsePositiveInt(String raw, String key) {
        try {
            int value = Integer.parseInt(raw);
            if (value <= 0) {
                throw new IllegalStateException(key + " must be > 0, got: " + raw);
            }
            return value;
        } catch (NumberFormatException ex) {
            throw new IllegalStateException(key + " must be a valid integer, got: " + raw, ex);
        }
    }

    private static long parsePositiveLong(String raw, String key) {
        try {
            long value = Long.parseLong(raw);
            if (value <= 0) {
                throw new IllegalStateException(key + " must be > 0, got: " + raw);
            }
            return value;
        } catch (NumberFormatException ex) {
            throw new IllegalStateException(key + " must be a valid long, got: " + raw, ex);
        }
    }

    private static void validateUri(String raw, String key) {
        try {
            URI uri = URI.create(raw);
            if (uri.getScheme() == null || uri.getHost() == null) {
                throw new IllegalStateException(key + " must include scheme and host: " + raw);
            }
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException(key + " is not a valid URI: " + raw, ex);
        }
    }

    private static String normalizePath(String raw, String key) {
        String value = requireNonBlank(raw, key);
        if (!value.startsWith("/")) {
            throw new IllegalStateException(key + " must start with '/', got: " + value);
        }
        return value.length() > 1 && value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }
}
