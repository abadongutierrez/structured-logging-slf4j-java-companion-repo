package com.jabaddon.structuredlogging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Section 6 — MDC in Multi-Threaded Environments.
 * Demonstrates that MDC context must be explicitly copied when
 * submitting work to a platform thread pool or virtual threads,
 * and cleared on the way out to keep pool threads clean.
 */
public class Step6MultiThreadedMdcMain {
    private static final Logger log = LoggerFactory.getLogger(Step6MultiThreadedMdcMain.class);

    public static void main(String[] args) throws Exception {
        log.info("Multi-threaded MDC demo started");
        ThreadPoolDemo.runDemo();
        VirtualThreadDemo.runDemo();
        log.info("Multi-threaded MDC demo ended");
    }
}
