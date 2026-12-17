package com.template.helidon.common.exception;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.template.helidon.common.response.ApiResponse;
import io.helidon.http.Status;
import io.helidon.webserver.http.ErrorHandler;
import io.helidon.webserver.http.ServerRequest;
import io.helidon.webserver.http.ServerResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Global HTTP error handler converting uncaught exceptions into structured {@link ApiResponse} JSON.
 */
public final class GlobalErrorHandler implements ErrorHandler<Throwable> {

    private static final Logger LOG = LoggerFactory.getLogger(GlobalErrorHandler.class);

    @Override
    public void handle(ServerRequest req, ServerResponse res, Throwable throwable) {
        if (throwable instanceof ApiException apiEx) {
            res.status(apiEx.status()).send(ApiResponse.error(apiEx.getMessage()));
            return;
        }

        if (isBadPayload(throwable)) {
            res.status(Status.BAD_REQUEST_400).send(ApiResponse.error("Malformed JSON request body"));
            return;
        }

        LOG.error(
                "Unhandled exception for {} {}",
                req.prologue().method(),
                req.path().path(),
                throwable);
        res.status(Status.INTERNAL_SERVER_ERROR_500).send(ApiResponse.error("Internal server error"));
    }

    private boolean isBadPayload(Throwable throwable) {
        Throwable cursor = throwable;
        while (cursor != null) {
            if (cursor instanceof JsonProcessingException || cursor instanceof IllegalArgumentException) {
                return true;
            }
            cursor = cursor.getCause();
        }
        return false;
    }
}
