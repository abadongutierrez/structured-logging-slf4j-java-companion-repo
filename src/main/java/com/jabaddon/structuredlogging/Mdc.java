package com.jabaddon.structuredlogging;

import org.slf4j.MDC;
import java.util.LinkedHashMap;
import java.util.Map;

public final class Mdc {
    private Mdc() {}

    @FunctionalInterface
    public interface Context extends AutoCloseable {
        @Override void close();  // no checked exception — try-with-resources needs no catch
    }

    public static Context with(Map<String, String> context) {
        context.forEach(MDC::put);
        return () -> context.keySet().forEach(MDC::remove);
    }

    public static Builder context() { return new Builder(); }

    public static final class Builder {
        private final Map<String, String> entries = new LinkedHashMap<>();

        public Builder put(String key, String value) {
            if (value != null) entries.put(key, value);
            return this;
        }

        public Context open() {
            entries.forEach(MDC::put);
            return () -> entries.keySet().forEach(MDC::remove);
        }
    }
}
