package com.jabaddon.structuredlogging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Section 4 — Adding Context with MDC.
 * Demonstrates attaching orderId and userId to every log statement
 * inside a single business operation via the Mdc utility.
 */
public class Step4MdcContextMain {
    private static final Logger log = LoggerFactory.getLogger(Step4MdcContextMain.class);

    public static void main(String[] args) {
        log.info("MDC context demo started");
        new OrderService().placeOrder("8821", "42", 99.00);
        log.info("MDC context demo ended");
    }
}
