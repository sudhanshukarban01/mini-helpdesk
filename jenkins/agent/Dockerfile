# Build tools for the application
FROM maven:3.9.12-eclipse-temurin-17 AS build-tools

# Jenkins agent runtime
FROM jenkins/inbound-agent:jdk21

USER root

RUN apt-get update \
    && apt-get install -y --no-install-recommends \
        git \
        ca-certificates \
    && rm -rf /var/lib/apt/lists/*

COPY --from=build-tools \
    /opt/java/openjdk \
    /opt/java/build-jdk17

COPY --from=build-tools \
    /usr/share/maven \
    /opt/maven

ENV MAVEN_HOME=/opt/maven
ENV PATH="/opt/maven/bin:${PATH}"

RUN mkdir -p /home/jenkins/agent /home/jenkins/.m2 \
    && chown -R jenkins:jenkins \
        /home/jenkins/agent \
        /home/jenkins/.m2

USER jenkins