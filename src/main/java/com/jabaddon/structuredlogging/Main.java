package com.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) throws Exception {
        // Section 3: basic JSON output
        log.info("Application started");

        // Section 7b: register RxJava scheduler hook at startup (before any observable runs)
        RxJavaDemo.setupScheduleHandler();

        // Section 4 + 5: MDC basics and correlation IDs
        new RequestHandler().handle(null);

        // Section 6a: platform thread pool MDC propagation
        ThreadPoolDemo.runDemo();

        // Section 6b: virtual thread MDC propagation
        VirtualThreadDemo.runDemo();

        // Section 7a: Project Reactor MDC propagation
        ReactorDemo.runDemo();

        // Section 7b: RxJava scheduler hook MDC propagation
        RxJavaDemo.runDemo();
    }
}
