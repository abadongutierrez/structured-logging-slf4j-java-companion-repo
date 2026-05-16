# Structured Logging with SLF4J — Companion Code

Code examples from the tutorial **Structured Logging with SLF4J and Java**.

## Prerequisites

- Java 21+
- `jq` (for verification)
- Docker (for containerized verification)

> Maven is not required locally — the Maven wrapper (`./mvnw`) downloads it automatically on first use.

## Quick Start

```bash
# Build and verify locally
chmod +x scripts/verify.sh
./scripts/verify.sh

# Build and run via Docker
docker build -t structured-logging-demo .
docker run --rm structured-logging-demo
```

## What This Demos

| File | Tutorial Section |
|---|---|
| `Step3JsonOutputMain.java` | Section 3 — basic JSON output |
| `Step4MdcContextMain.java` | Section 4 — MDC context |
| `Step5CorrelationIdMain.java` | Section 5 — correlation IDs |
| `Step6MultiThreadedMdcMain.java` | Section 6 — platform thread and virtual thread MDC propagation |
| `Step7ReactiveMdcMain.java` | Section 7 — Project Reactor and RxJava MDC propagation |
| `Step8OtelMain.java` | Section 8 — OpenTelemetry span context |

Supporting classes: `OrderService.java`, `RequestHandler.java`, `ThreadPoolDemo.java`, `VirtualThreadDemo.java`, `ReactorDemo.java`, `RxJavaDemo.java`, `OtelOrderService.java`, `Mdc.java`.

## License

MIT
# structured-logging-slf4j-java-companion-repo
