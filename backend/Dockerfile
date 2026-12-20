FROM maven:3.9-eclipse-temurin-21@sha256:99e61abcff91a9b1333463bd8451fb18495d6eba9250ac66a338b518f8278320 AS java-builder
WORKDIR /build
COPY backend/pom.xml .
COPY backend/src ./src
RUN --mount=type=cache,target=/root/.m2 mvn -B -ntp package

FROM node:25-alpine@sha256:bdf2cca6fe3dabd014ea60163eca3f0f7015fbd5c7ee1b0e9ccb4ced6eb02ef4 AS reporter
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
