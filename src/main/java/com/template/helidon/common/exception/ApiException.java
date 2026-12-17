package com.template.helidon.common.exception;

import io.helidon.http.Status;

/**
 * Domain/HTTP exception mapped to a structured {@code ApiResponse} JSON error.
 */
public class ApiException extends RuntimeException {

    private static final long serialVersionUID = 1L;
    private final transient Status status;

    public ApiException(Status status, String message) {
        super(message);
        this.status = status;
    }

    public Status status() {
        return status;
    }

    public static ApiException badRequest(String message) {
        return new ApiException(Status.BAD_REQUEST_400, message);
    }

    public static ApiException notFound(String message) {
        return new ApiException(Status.NOT_FOUND_404, message);
    }
}
