package com.example;

import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

public class RequestHandler {
    private static final Logger log = LoggerFactory.getLogger(RequestHandler.class);
    private static final String TRACE_ID = "traceId";

    public void handle(String incomingTraceId) {
        String traceId = (incomingTraceId != null) ? incomingTraceId : UUID.randomUUID().toString();
        MDC.put(TRACE_ID, traceId);
        try {
            log.info("Request received");
            new OrderService().placeOrder("8821", "42", 99.00);
            log.info("Request completed");
        } finally {
            MDC.remove(TRACE_ID);
        }
    }
}
