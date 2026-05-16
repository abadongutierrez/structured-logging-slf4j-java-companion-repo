FROM eclipse-temurin:21-jdk-jammy AS builder
WORKDIR /app
COPY .mvn .mvn
COPY mvnw .
RUN chmod +x mvnw
COPY pom.xml .
# Cache dependency layer — re-runs only when pom.xml changes
RUN ./mvnw dependency:resolve --no-transfer-progress -q 2>/dev/null || true
COPY src ./src
RUN ./mvnw package -q -DskipTests --no-transfer-progress

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
RUN apt-get update && apt-get install -y --no-install-recommends jq && rm -rf /var/lib/apt/lists/*
COPY --from=builder /app/target/structured-logging-demo-1.0-SNAPSHOT.jar target/structured-logging-demo-1.0-SNAPSHOT.jar
COPY scripts/verify.sh scripts/verify.sh
RUN chmod +x scripts/verify.sh
CMD ["./scripts/verify.sh"]
