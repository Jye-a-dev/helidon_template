package com.template.helidon.common.openapi;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import io.helidon.common.media.type.MediaTypes;
import io.helidon.http.Status;
import io.helidon.webserver.http.Handler;
import io.helidon.webserver.http.ServerRequest;
import io.helidon.webserver.http.ServerResponse;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.yaml.snakeyaml.Yaml;

/**
 * Serves {@code META-INF/openapi.yaml} as canonical OpenAPI 3.0.3 JSON regardless of {@code Accept} header.
 */
public final class OpenApiJsonHandler implements Handler {

    private static final String SPEC_RESOURCE = "META-INF/openapi.yaml";
    private final byte[] cachedJsonBytes;

    public OpenApiJsonHandler() {
        this.cachedJsonBytes = loadAsJsonBytes();
    }

    @Override
    public void handle(ServerRequest req, ServerResponse res) {
        res.status(Status.OK_200);
        res.headers().contentType(MediaTypes.APPLICATION_JSON);
        res.send(cachedJsonBytes);
    }

    private byte[] loadAsJsonBytes() {
        ClassLoader cl = OpenApiJsonHandler.class.getClassLoader();
        try (InputStream in = cl.getResourceAsStream(SPEC_RESOURCE)) {
            if (in == null) {
                throw new IllegalStateException("Missing OpenAPI specification: " + SPEC_RESOURCE);
            }
            Object parsed = new Yaml().load(in);
            ObjectMapper mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
            return mapper.writeValueAsString(parsed).getBytes(StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to serialize OpenAPI spec to JSON", ex);
        }
    }
}
