# Structured Logging with SLF4J — Companion Code

Code examples from the tutorial **Structured Logging with SLF4J and Java**.

## Prerequisites

- Java 21+
- Maven 3.8+
- `jq` (for verification)
- Docker (for containerized verification)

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
| `Main.java` | Section 3 — basic JSON output |
| `OrderService.java` | Section 4 — MDC context |
| `RequestHandler.java` | Section 5 — correlation IDs |
| `ThreadPoolDemo.java` | Section 6 — platform thread MDC propagation |
| `VirtualThreadDemo.java` | Section 6 — virtual thread MDC propagation |
| `ReactorDemo.java` | Section 7 — Project Reactor MDC via contextWrite |
| `RxJavaDemo.java` | Section 7 — RxJava MDC via setScheduleHandler |

## License

MIT
