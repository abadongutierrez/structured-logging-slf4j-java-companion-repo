package com.jabaddon.structuredlogging;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

public class ThreadPoolDemo {
    private static final Logger log = LoggerFactory.getLogger(ThreadPoolDemo.class);

    public static void runDemo() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(4);
        MDC.put("traceId", UUID.randomUUID().toString());
        try {
            Map<String, String> mdcContext = MDC.getCopyOfContextMap();

            Future<?> future = pool.submit(() -> {
                if (mdcContext != null) {
                    MDC.setContextMap(mdcContext);
                }
                try {
                    log.info("Async task running");
                } finally {
                    MDC.clear();
                }
            });
            future.get();
        } finally {
            MDC.clear();
            pool.shutdown();
        }
    }
}
