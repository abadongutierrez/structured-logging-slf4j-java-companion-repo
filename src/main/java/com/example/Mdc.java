package com.example;

import org.slf4j.MDC;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Utility class for managing SLF4J MDC (Mapped Diagnostic Context) as a single AutoCloseable.
 * Use with try-with-resources to ensure all keys are removed when the block exits.
 *
 * <p>Tutorial section 4: Adding Context with MDC
 */
public final class Mdc {
    private Mdc() {}

    /**
     * Put all entries from the given map into MDC and return an AutoCloseable that removes them.
     * Use with try-with-resources.
     *
     * <p>Note: uses Map.of() semantics — throws NullPointerException if any value is null.
     * For nullable values, use {@link #context()} instead.
     */
    public static AutoCloseable with(Map<String, String> context) {
        context.forEach(MDC::put);
        return () -> context.keySet().forEach(MDC::remove);
    }

    /** Returns a Builder for incrementally constructing an MDC context. Null values are skipped. */
    public static Builder context() { return new Builder(); }

    public static final class Builder {
        private final Map<String, String> entries = new LinkedHashMap<>();

        public Builder put(String key, String value) {
            if (value != null) entries.put(key, value);
            return this;
        }

        public AutoCloseable open() {
            entries.forEach(MDC::put);
            return () -> entries.keySet().forEach(MDC::remove);
        }
    }
}
