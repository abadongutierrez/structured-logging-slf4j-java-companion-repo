package com.jabaddon.structuredlogging;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

public class VirtualThreadDemo {
    private static final Logger log = LoggerFactory.getLogger(VirtualThreadDemo.class);

    public static void runDemo() throws Exception {
        ExecutorService virtualPool = Executors.newVirtualThreadPerTaskExecutor();
        MDC.put("traceId", UUID.randomUUID().toString());
        try {
            Map<String, String> mdcContext = MDC.getCopyOfContextMap();

            Future<?> future = virtualPool.submit(() -> {
                if (mdcContext != null) {
                    MDC.setContextMap(mdcContext);
                }
                try {
                    log.info("Virtual thread task running");
                } finally {
                    MDC.clear();
                }
            });
            future.get();
        } finally {
            MDC.clear();
            virtualPool.shutdown();
        }
    }
}
