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
    ./mvnw package -q -DskipTests --no-transfer-progress
fi

echo "=== Running demos ==="

run_class() {
    java -cp "$JAR" "$1" 2>&1
}

OUTPUT_3=$(run_class com.jabaddon.structuredlogging.Step3JsonOutputMain);      EXIT_3=$?
OUTPUT_4=$(run_class com.jabaddon.structuredlogging.Step4MdcContextMain);      EXIT_4=$?
OUTPUT_5=$(run_class com.jabaddon.structuredlogging.Step5CorrelationIdMain);   EXIT_5=$?
OUTPUT_6=$(run_class com.jabaddon.structuredlogging.Step6MultiThreadedMdcMain); EXIT_6=$?
OUTPUT_7=$(run_class com.jabaddon.structuredlogging.Step7ReactiveMdcMain);     EXIT_7=$?
OUTPUT_8=$(run_class com.jabaddon.structuredlogging.Step8OtelMain);            EXIT_8=$?

LOG_OUTPUT=$(printf '%s\n%s\n%s\n%s\n%s\n%s' \
    "$OUTPUT_3" "$OUTPUT_4" "$OUTPUT_5" "$OUTPUT_6" "$OUTPUT_7" "$OUTPUT_8")

echo "$LOG_OUTPUT"
echo ""

ALL_CLEAN=$([ $EXIT_3 -eq 0 ] && [ $EXIT_4 -eq 0 ] && [ $EXIT_5 -eq 0 ] && \
            [ $EXIT_6 -eq 0 ] && [ $EXIT_7 -eq 0 ] && [ $EXIT_8 -eq 0 ] && echo true || echo false)

echo "=== Verification ==="

check "All demos exited cleanly" "$ALL_CLEAN"

JSON_ARRAY=$(echo "$LOG_OUTPUT" | jq -R 'fromjson?' 2>/dev/null | jq -s '[.[] | select(. != null)]' 2>/dev/null)

check "Log output contains JSON lines" \
    "$(echo "$JSON_ARRAY" | jq 'length > 0' 2>/dev/null)"

check "Log lines carry a level field" \
    "$(echo "$JSON_ARRAY" | jq '[.[] | select(.level != null)] | length > 0' 2>/dev/null)"

check "Application started log is INFO (Step 3)" \
    "$(echo "$JSON_ARRAY" | jq '[.[] | select(.message == "Application started" and .level == "INFO")] | length > 0' 2>/dev/null)"

check "Order placed log carries orderId (Step 4 — MDC basic)" \
    "$(echo "$JSON_ARRAY" | jq '[.[] | select((.message | test("Order placed")) and .orderId != null)] | length > 0' 2>/dev/null)"

check "Order placed log carries userId (Step 4 — MDC basic)" \
    "$(echo "$JSON_ARRAY" | jq '[.[] | select((.message | test("Order placed")) and .userId != null)] | length > 0' 2>/dev/null)"

check "Request received log carries traceId (Step 5 — correlation ID)" \
    "$(echo "$JSON_ARRAY" | jq '[.[] | select(.message == "Request received" and .traceId != null)] | length > 0' 2>/dev/null)"

check "Order placed log carries traceId (Step 5 — correlation ID propagation)" \
    "$(echo "$JSON_ARRAY" | jq '[.[] | select((.message | test("Order placed")) and .traceId != null)] | length > 0' 2>/dev/null)"

check "Async task log carries traceId (Step 6 — platform thread MDC)" \
    "$(echo "$JSON_ARRAY" | jq '[.[] | select(.message == "Async task running" and .traceId != null)] | length > 0' 2>/dev/null)"

check "Virtual thread task log carries traceId (Step 6 — virtual thread MDC)" \
    "$(echo "$JSON_ARRAY" | jq '[.[] | select(.message == "Virtual thread task running" and .traceId != null)] | length > 0' 2>/dev/null)"

check "Reactor log carries traceId (Step 7 — reactive MDC)" \
    "$(echo "$JSON_ARRAY" | jq '[.[] | select(.message == "Processing order" and .traceId != null)] | length > 0' 2>/dev/null)"

check "RxJava log carries traceId (Step 7 — RxJava scheduler hook MDC)" \
    "$(echo "$JSON_ARRAY" | jq '[.[] | select(.message == "RxJava processing order" and .traceId != null)] | length > 0' 2>/dev/null)"

check "OTel log carries traceId (Step 8 — OTel span context)" \
    "$(echo "$JSON_ARRAY" | jq '[.[] | select(.message == "OTel order processing started" and .traceId != null)] | length > 0' 2>/dev/null)"

check "OTel traceId is a W3C 32-char hex string (Step 8)" \
    "$(echo "$JSON_ARRAY" | jq '[.[] | select(.message == "OTel order processing started" and (.traceId | test("^[0-9a-f]{32}$")))] | length > 0' 2>/dev/null)"

echo ""
echo "=== Results: $PASS passed, $FAIL failed ==="

if [ "$FAIL" -gt 0 ]; then
    exit 1
fi
echo "All checks passed."
