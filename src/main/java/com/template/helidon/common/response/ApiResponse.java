package com.template.helidon.common.response;

import java.time.Instant;

/**
 * Standard envelope returned by all API endpoints.
 *
 * @param success   whether the request succeeded
 * @param data      payload data (null on errors)
 * @param message   human-readable summary
 * @param timestamp UTC timestamp when the response was produced
 * @param <T>       payload type
 */
public record ApiResponse<T>(boolean success, T data, String message, Instant timestamp) {

    public static <T> ApiResponse<T> ok(T data, String message) {
        return new ApiResponse<>(true, data, message, Instant.now());
    }

    public static ApiResponse<Void> error(String message) {
        return new ApiResponse<>(false, null, message, Instant.now());
    }
}
