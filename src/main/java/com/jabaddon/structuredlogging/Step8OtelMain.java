package com.jabaddon.structuredlogging;

import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Bonus — OpenTelemetry as a drop-in replacement for the manual UUID-based
 * correlation IDs from Step 5. OTel trace IDs are W3C-compliant 128-bit hex
 * strings recognized by Datadog, Jaeger, Grafana Tempo, and every major
 * observability platform.
 *
 * The SDK is registered globally here, before OtelOrderService is loaded.
 * That class fetches its Tracer from GlobalOpenTelemetry — the same pattern
 * as SLF4J's LoggerFactory — so no Tracer reference needs to be passed around.
 *
 * In production, the OTel Java agent or framework auto-configuration handles
 * this registration. The manual bridge (OTel span → MDC) shown in
 * OtelOrderService is replaced by opentelemetry-logback-mdc-1.0, which
 * injects traceId and spanId automatically for every log line inside a span.
 */
public class Step8OtelMain {

    private static final Logger log = LoggerFactory.getLogger(Step8OtelMain.class);

    public static void main(String[] args) {
        // Register before any class that holds a Tracer static field is touched.
        OpenTelemetrySdk sdk = OpenTelemetrySdk.builder()
                .setTracerProvider(SdkTracerProvider.builder().build())
                .buildAndRegisterGlobal();

        log.info("OTel demo started");

        // OtelOrderService is first loaded here — after buildAndRegisterGlobal() —
        // so its static Tracer field resolves to the real SDK, not a no-op.
        OtelOrderService service = new OtelOrderService();
        service.processOrder("8821", "42");
        service.processOrder("9103", "17");

        log.info("OTel demo ended");

        sdk.close();
    }
}
