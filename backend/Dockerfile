# Stage 1: Build Java backend
FROM maven:3.9.6-eclipse-temurin-21 AS java-builder
WORKDIR /app
COPY backend/pom.xml .
RUN mvn dependency:go-offline -q
COPY backend/src ./src
RUN mvn package -DskipTests -q

# Stage 2: Install Node.js report generator dependencies
FROM node:20-alpine AS node-builder
WORKDIR /report
COPY frontend/package*.json ./
RUN npm ci
COPY frontend/ ./

# Stage 3: Final runtime image — Java + Node.js
FROM eclipse-temurin:21-jre-alpine
LABEL org.opencontainers.image.title="APIGuard" \
      org.opencontainers.image.description="API Evolution Intelligence Platform" \
      org.opencontainers.image.source="https://github.com/gouravsukhija/apiguard"

RUN apk add --no-cache nodejs

WORKDIR /app
RUN addgroup -S apiguard && adduser -S -G apiguard apiguard

COPY --from=java-builder /app/target/apiguard-*.jar apiguard.jar
COPY --from=node-builder /report /report
COPY backend/docker-entrypoint.sh .

RUN chown -R apiguard:apiguard /app /report && chmod +x docker-entrypoint.sh

USER apiguard
EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
  CMD sh -c 'wget -q -O/dev/null http://localhost:8080/actuator/health 2>&1; exit_code=$?; [ $exit_code -ne 4 ]'

ENTRYPOINT ["/app/docker-entrypoint.sh"]
