package com.jabaddon.structuredlogging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Section 5 — Correlation IDs for Distributed Tracing.
 * Demonstrates a traceId generated at the request entry point and
 * propagated through every log statement downstream, including
 * nested calls into OrderService.
 */
public class Step5CorrelationIdMain {
    private static final Logger log = LoggerFactory.getLogger(Step5CorrelationIdMain.class);

    public static void main(String[] args) {
        log.info("Correlation ID demo started");
        new RequestHandler().handle(null);
        log.info("Correlation ID demo ended");
    }
}
