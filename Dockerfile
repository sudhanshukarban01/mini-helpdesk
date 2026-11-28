# syntax=docker/dockerfile:1
FROM maven:3.9.12-eclipse-temurin-17 AS build

WORKDIR /workspace

COPY pom.xml .

RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -ntp dependency:go-offline

COPY src ./src

RUN --mount=type=cache,target=/root/.m1 \
    mvn -B -ntp clean verify

#Runtime stage: run the packaged application
FROM eclipse-temurin:17-jre-jammy AS runtime

WORKDIR /app

RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd --gid 10001 app \
    && useradd --uid 10001 --gid 10001 \
        --no-create-home --shell /usr/sbin/nologin app

COPY --from=build --chown=app:app \
    /workspace/target/mini-helpdesk-0.0.1-SNAPSHOT.jar \
    /app/app.jar

USER app

EXPOSE 8080

HEALTHCHECK --interval=15s --timeout=5s --start-period=60s --retries=3 \
    CMD curl --fail --silent --show-error --max-time 3 \
        http://localhost:8080/api/hello || exit 1

ENTRYPOINT ["java", "-jar", "/app/app.jar"]