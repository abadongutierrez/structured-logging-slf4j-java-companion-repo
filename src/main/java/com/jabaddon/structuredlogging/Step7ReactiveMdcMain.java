package com.jabaddon.structuredlogging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Section 7 — MDC in Reactive Environments.
 * Demonstrates MDC propagation through a Project Reactor pipeline
 * and an RxJava observable. The RxJava scheduler hook must be
 * registered before any observable runs.
 */
public class Step7ReactiveMdcMain {
    private static final Logger log = LoggerFactory.getLogger(Step7ReactiveMdcMain.class);

    public static void main(String[] args) {
        // Register the RxJava scheduler hook first — before any observable runs.
        RxJavaDemo.setupScheduleHandler();

        log.info("Reactive MDC demo started");
        ReactorDemo.runDemo();
        RxJavaDemo.runDemo();
        log.info("Reactive MDC demo ended");
    }
}
