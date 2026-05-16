package com.jabaddon.structuredlogging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Section 3 — Configuring JSON Output.
 * Demonstrates that every log event is emitted as a JSON object
 * once LogstashEncoder is wired up in logback.xml.
 */
public class Step3JsonOutputMain {
    private static final Logger log = LoggerFactory.getLogger(Step3JsonOutputMain.class);

    public static void main(String[] args) {
        log.info("Application started");
        log.info("Application ended");
    }
}
