package com.jabaddon.structuredlogging;

import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import reactor.core.publisher.Mono;
import reactor.util.context.Context;

public class ReactorDemo {
    private static final Logger log = LoggerFactory.getLogger(ReactorDemo.class);

    public static void runDemo() {
        String traceId = UUID.randomUUID().toString();
        String orderId = "8821";

        Mono.just(orderId)
            .doOnEach(signal -> {
                if (signal.isOnNext() || signal.isOnError()) {
                    Map<String, String> mdcContext = signal.getContextView()
                        .<Map<String, String>>getOrDefault("MDC_CONTEXT", Map.of());
                    MDC.setContextMap(mdcContext);
                    if (signal.isOnNext()) {
                        log.info("Processing order");
                    }
                    MDC.clear();
                }
            })
            .map(id -> "processed-" + id)
            .contextWrite(Context.of("MDC_CONTEXT", Map.of("traceId", traceId, "orderId", orderId)))
            .block();
    }
}
