package com.jabaddon.structuredlogging;

import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RequestHandler {
    private static final Logger log = LoggerFactory.getLogger(RequestHandler.class);

    public void handle(String incomingTraceId) {
        String traceId = (incomingTraceId != null) ? incomingTraceId : UUID.randomUUID().toString();
        try (var ctx = Mdc.with(Map.of("traceId", traceId))) {
            log.info("Request received");
            new OrderService().placeOrder("8821", "42", 99.00);
            log.info("Request completed");
        }
    }
}
