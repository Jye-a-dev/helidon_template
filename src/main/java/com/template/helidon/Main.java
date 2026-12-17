package com.template.helidon;

import com.template.helidon.config.EnvConfig;
import io.helidon.webserver.WebServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.bridge.SLF4JBridgeHandler;

/**
 * Thin application entrypoint bootstrapping SLF4J logging, fail-fast configuration, and Helidon SE 4.
 */
public final class Main {

    private static final Logger LOG = LoggerFactory.getLogger(Main.class);

    private Main() {}

    public static void main(String[] args) {
        SLF4JBridgeHandler.removeHandlersForRootLogger();
        SLF4JBridgeHandler.install();

        EnvConfig envConfig = EnvConfig.load();
        WebServer server = ServerApp.buildServer(envConfig);

        Runtime.getRuntime()
                .addShutdownHook(new Thread(
                        () -> {
                            LOG.info("Shutting down Helidon SE 4 server...");
                            server.stop();
                        },
                        "shutdown-hook"));

        server.start();

        LOG.info(
                "Server started on http://0.0.0.0:{} (env={}, docs={}, docsJson=/docs-json, apiPrefix={})",
                server.port(),
                envConfig.appEnv(),
                envConfig.swaggerPath(),
                envConfig.apiPrefix());
    }
}
