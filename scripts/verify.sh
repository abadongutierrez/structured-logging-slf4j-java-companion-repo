#!/usr/bin/env bash
set -uo pipefail

PASS=0
FAIL=0
JAR="target/structured-logging-demo-1.0-SNAPSHOT.jar"

check() {
    local desc="$1"
    local result="$2"
    if [ "$result" = "true" ]; then
        echo "[PASS] $desc"
        PASS=$((PASS + 1))
    else
        echo "[FAIL] $desc"
        FAIL=$((FAIL + 1))
    fi
}

if [ ! -f "$JAR" ]; then
    echo "=== Building project ==="
    mvn package -q -DskipTests --no-transfer-progress
fi

echo "=== Running application ==="
LOG_OUTPUT=$(java -jar "$JAR" 2>&1)
APP_EXIT=$?
echo "$LOG_OUTPUT"
echo ""

echo "=== Verification ==="

check "Application exited cleanly" \
    "$([ $APP_EXIT -eq 0 ] && echo true || echo false)"

# Collect lines that are valid JSON objects
JSON_ARRAY=$(echo "$LOG_OUTPUT" | jq -R 'fromjson?' 2>/dev/null | jq -s '[.[] | select(. != null)]' 2>/dev/null)

check "Log output contains JSON lines" \
    "$(echo "$JSON_ARRAY" | jq 'length > 0' 2>/dev/null)"

check "Log lines carry a level field" \
    "$(echo "$JSON_ARRAY" | jq '[.[] | select(.level != null)] | length > 0' 2>/dev/null)"

check "Application started log is INFO" \
    "$(echo "$JSON_ARRAY" | jq '[.[] | select(.message == "Application started" and .level == "INFO")] | length > 0' 2>/dev/null)"

check "Order placed log carries orderId (MDC basic)" \
    "$(echo "$JSON_ARRAY" | jq '[.[] | select((.message | test("Order placed")) and .orderId != null)] | length > 0' 2>/dev/null)"

check "Order placed log carries userId (MDC basic)" \
    "$(echo "$JSON_ARRAY" | jq '[.[] | select((.message | test("Order placed")) and .userId != null)] | length > 0' 2>/dev/null)"

check "Request received log carries traceId (correlation ID)" \
    "$(echo "$JSON_ARRAY" | jq '[.[] | select(.message == "Request received" and .traceId != null)] | length > 0' 2>/dev/null)"

check "Order placed log carries traceId (correlation ID propagation)" \
    "$(echo "$JSON_ARRAY" | jq '[.[] | select((.message | test("Order placed")) and .traceId != null)] | length > 0' 2>/dev/null)"

check "Async task log carries traceId (platform thread MDC propagation)" \
    "$(echo "$JSON_ARRAY" | jq '[.[] | select(.message == "Async task running" and .traceId != null)] | length > 0' 2>/dev/null)"

check "Virtual thread task log carries traceId (virtual thread MDC propagation)" \
    "$(echo "$JSON_ARRAY" | jq '[.[] | select(.message == "Virtual thread task running" and .traceId != null)] | length > 0' 2>/dev/null)"

check "Reactor log carries traceId (reactive MDC propagation)" \
    "$(echo "$JSON_ARRAY" | jq '[.[] | select(.message == "Processing order" and .traceId != null)] | length > 0' 2>/dev/null)"

check "RxJava log carries traceId (RxJava scheduler hook MDC propagation)" \
    "$(echo "$JSON_ARRAY" | jq '[.[] | select(.message == "RxJava processing order" and .traceId != null)] | length > 0' 2>/dev/null)"

echo ""
echo "=== Results: $PASS passed, $FAIL failed ==="

if [ "$FAIL" -gt 0 ]; then
    exit 1
fi
echo "All checks passed."
