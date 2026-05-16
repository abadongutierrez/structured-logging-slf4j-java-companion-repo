package com.jabaddon.structuredlogging;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import io.reactivex.rxjava3.schedulers.Schedulers;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

public class RxJavaDemo {
    private static final Logger log = LoggerFactory.getLogger(RxJavaDemo.class);

    // Call once at application startup — before any RxJava observable runs.
    // setScheduleHandler replaces any previously registered handler, so calling it twice
    // silently discards the first. Don't do that.
    public static void setupScheduleHandler() {
        RxJavaPlugins.setScheduleHandler(runnable -> {
            Map<String, String> mdcContext = MDC.getCopyOfContextMap();
            return () -> {
                if (mdcContext != null) {
                    MDC.setContextMap(mdcContext);
                }
                try {
                    runnable.run();
                } finally {
                    MDC.clear();
                }
            };
        });
    }

    public static void runDemo() {
        MDC.put("traceId", UUID.randomUUID().toString());
        try {
            Observable.just("8821")
                .subscribeOn(Schedulers.io())
                .map(id -> {
                    log.info("RxJava processing order");
                    return "processed-" + id;
                })
                .blockingSubscribe(result -> log.info("RxJava task completed: result={}", result));
        } finally {
            MDC.clear();
        }
    }
}
