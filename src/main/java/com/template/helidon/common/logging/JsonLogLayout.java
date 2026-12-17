package com.template.helidon.common.logging;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.classic.spi.IThrowableProxy;
import ch.qos.logback.classic.spi.ThrowableProxyUtil;
import ch.qos.logback.core.LayoutBase;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Structured single-line JSON Logback layout with MDC {@code requestId} support.
 */
public class JsonLogLayout extends LayoutBase<ILoggingEvent> {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Override
    public String doLayout(ILoggingEvent event) {
        Map<String, Object> record = new LinkedHashMap<>();
        record.put("timestamp", Instant.ofEpochMilli(event.getTimeStamp()).toString());
        record.put("level", event.getLevel().toString());
        record.put("logger", event.getLoggerName());
        record.put("thread", event.getThreadName());

        String requestId = event.getMDCPropertyMap().get("requestId");
        if (requestId != null && !requestId.isBlank()) {
            record.put("requestId", requestId);
        }

        record.put("message", event.getFormattedMessage());

        IThrowableProxy throwable = event.getThrowableProxy();
        if (throwable != null) {
            record.put("stackTrace", ThrowableProxyUtil.asString(throwable));
        }

        try {
            return MAPPER.writeValueAsString(record) + System.lineSeparator();
        } catch (JsonProcessingException ex) {
            return "{\"level\":\"ERROR\",\"message\":\"Failed to serialize log event\"}" + System.lineSeparator();
        }
    }
}
