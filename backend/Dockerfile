FROM maven:3.10.2-eclipse-temurin-27@sha256:f290c21ed5f807f94c4d9cb4bfd7d73fa2be3b3905ee508130352935eea0e23f AS java-builder
WORKDIR /build
COPY backend/pom.xml .
COPY backend/src ./src
RUN --mount=type=cache,target=/root/.m2 mvn -B -ntp package

FROM node:24-alpine@sha256:deb5d6677935319519001805859a80efb24b45a7e9e291f574809f3b938eba6f AS reporter
WORKDIR /report
COPY backend/report-runtime/package*.json ./
RUN npm ci --ignore-scripts --no-fund --no-audit
COPY frontend/tsconfig.json frontend/tailwind.config.ts ./
COPY frontend/scripts/generate-report.tsx frontend/scripts/tsconfig.json ./scripts/
COPY frontend/lib ./lib
COPY frontend/types ./types
COPY frontend/components ./components

FROM eclipse-temurin:21-jre-alpine@sha256:5d7689f47d670aca766b9503a70bccc2d73b4eb9221ae8f714ae958313c4ce70
LABEL org.opencontainers.image.title="APIGuard" \
      org.opencontainers.image.source="https://github.com/gouravsukhija/apiguard" \
      org.opencontainers.image.licenses="Apache-2.0"
WORKDIR /app
COPY --from=java-builder /build/target/apiguard-*.jar apiguard.jar
COPY --from=reporter /usr/local/bin/node /usr/local/bin/node
RUN apk upgrade --no-cache && apk add --no-cache libstdc++
COPY --from=reporter /report /report
COPY LICENSE THIRD_PARTY.md ./
COPY --chmod=755 backend/docker-entrypoint.sh .
RUN node --version && addgroup -S -g 10001 apiguard && adduser -S -u 10001 -G apiguard apiguard
ENV SERVER_ADDRESS=0.0.0.0 TSX_DISABLE_CACHE=1
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["/app/docker-entrypoint.sh"]
