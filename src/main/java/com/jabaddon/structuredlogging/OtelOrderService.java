package com.jabaddon.structuredlogging;

import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Scope;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

public class OtelOrderService {

    private static final Logger log = LoggerFactory.getLogger(OtelOrderService.class);

    // Same pattern as SLF4J Logger — one field per class, no passing required.
    // GlobalOpenTelemetry resolves to the SDK registered in main() before this class is loaded.
    private static final Tracer tracer = GlobalOpenTelemetry.getTracer("structured-logging-demo");

    public void processOrder(String orderId, String userId) {
        Span span = tracer.spanBuilder("processOrder").startSpan();
        try (Scope scope = span.makeCurrent()) {
            String traceId = span.getSpanContext().getTraceId();
            try (var ctx = Mdc.with(Map.of(
                    "traceId", traceId,
                    "orderId", orderId,
                    "userId", userId))) {
                log.info("OTel order processing started");
                log.info("OTel order processing completed");
            }
        } finally {
            span.end();
        }
    }
}
