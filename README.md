# Mini Helpdesk

A Spring Boot REST API for managing support tickets and ticket comments.

This repository will also serve as a local learning project for CI/CD,
containerization, Kubernetes, and observability.

## Current functionality

- Create, list, retrieve, update, and delete tickets.
- Add comments to tickets and list ticket comments.
- Validate incoming requests.
- Return structured API errors.
- Persist tickets and comments in PostgreSQL.
- Delete a ticket and its comments transactionally.

## Technology stack

Currently implemented:

- Java 17
- Spring Boot
- Maven
- Spring Data JPA and Hibernate
- PostgreSQL
- JUnit and Spring MockMvc
- H2 for isolated API tests
- Docker and Docker Compose for local Jenkins infrastructure
- Jenkins controller and a separate Java build agent

Planned:

- SonarQube and Trivy
- kind, Kubernetes, and Helm
- Argo CD
- Prometheus and Grafana

## Application structure

HTTP requests flow through:

Controller → Service → Repository → PostgreSQL

Request DTOs define incoming data.
Response objects define outgoing data.
JPA entities represent stored database state.

## Prerequisites

- Java 17
- Maven
- A running PostgreSQL database

Docker Desktop is needed when using the existing local PostgreSQL container.
The automated API tests use H2 and do not require Docker.

## Local configuration

Create a `.env` file in the repository root using `.env.example` as a guide.

Set DB_PASSWORD to the existing PostgreSQL password.

The default database URL is:

jdbc:postgresql://localhost:5433/mini_helpdesk

The default database username is:

helpdesk

The application imports `.env` as Java properties.
Use Java-properties-compatible values; shell-style quoting is not removed.

Never commit the real `.env` file.

## Build and test

```bash
mvn clean verify
```

The current tests cover:

- Ticket creation, retrieval, updates, comments, and deletion.
- Request validation.
- Structured errors for missing tickets.

Tests use an isolated H2 database.
PostgreSQL connectivity is verified separately by running the application.

## Run locally

Start PostgreSQL, then run from the repository root:

```bash
mvn spring-boot:run
```

The application listens on:

http://localhost:8080

Stop the application using Ctrl+C.

## API endpoints

| Method | Endpoint | Purpose |
| --- | --- | --- |
| POST | /api/tickets | Create a ticket |
| GET | /api/tickets | List tickets |
| GET | /api/tickets/{id} | Retrieve a ticket |
| PUT | /api/tickets/{id} | Update a ticket |
| DELETE | /api/tickets/{id} | Delete a ticket |
| POST | /api/tickets/{ticketId}/comments | Add a comment |
| GET | /api/tickets/{ticketId}/comments | List comments |

## CI/CD project goal

Build a traceable delivery workflow that:

1. Checks out source code.
2. Builds and tests the application.
3. Enforces quality and security checks.
4. Publishes a versioned Docker image.
5. Deploys to local Kubernetes staging.
6. Runs smoke tests.
7. Promotes the same image after approval.
8. Supports monitoring and rollback.

Staging and production will be separate local learning environments.
They will not provide real infrastructure high availability.

## Local Jenkins setup

The Jenkins controller manages jobs, credentials, scheduling, and build history.
A separate inbound agent checks out the repository and executes Maven builds.
The controller has zero build executors; `java-agent` has one executor and the
labels `java17 maven linux`.

Jenkins runs on Java 21. Application builds use Java 17 from
`/opt/java/build-jdk17` and Maven from `/opt/maven` inside the agent image.
The agent connects to `http://controller:8080/` using WebSocket transport.
The browser-facing Jenkins URL is http://localhost:8081/.

### Files and prerequisites

- `jenkins/compose.yaml`: controller, agent, network, and persistent volumes.
- `jenkins/agent/Dockerfile`: inbound agent with Git, Maven, and the build JDK.
- `jenkins/.env.example`: example agent configuration without credentials.
- Docker Desktop must be running. Keep other unused lab services stopped on
  memory-constrained machines.

All commands below run from the repository root.

### First-time setup

Create `jenkins/.env` using `jenkins/.env.example` as a guide. Initially leave
`JENKINS_AGENT_SECRET` empty, then start only the controller:

```bash
docker compose --env-file jenkins/.env -f jenkins/compose.yaml up -d controller
```

Retrieve the initial administrator password locally:

```bash
docker compose --env-file jenkins/.env -f jenkins/compose.yaml exec controller cat /var/jenkins_home/secrets/initialAdminPassword
```

Open http://localhost:8081/, install the suggested plugins, and create an
administrator account. Confirm Git, Pipeline, Credentials Binding, and JUnit
plugins are installed. Set the built-in node's executor count to zero.

Register a permanent agent named `java-agent` with one executor, remote root
`/home/jenkins/agent`, and labels `java17 maven linux`. Restrict it to jobs with
matching label expressions and select the inbound connection launch method.
Copy the generated agent secret into `jenkins/.env` as `JENKINS_AGENT_SECRET`.
Never commit that file or include the secret in logs or screenshots.

Build the agent and start it:

```bash
docker compose --env-file jenkins/.env -f jenkins/compose.yaml --profile agent build agent
docker compose --env-file jenkins/.env -f jenkins/compose.yaml --profile agent up -d
```

Confirm the agent is online in Jenkins. After changing its environment file,
recreate the agent container to apply the changes.

### Bootstrap build job

Create a Freestyle job named `mini-helpdesk-bootstrap` and restrict it to the
`java17` label. Configure Git checkout of this repository's `main` branch.
Private repositories require a read-only Git credential stored in Jenkins
Credentials, not in the repository URL or build script.

Use this Execute shell build step:

```sh
#!/bin/sh
set -eu
export JAVA_HOME=/opt/java/build-jdk17
export PATH="$JAVA_HOME/bin:/opt/maven/bin:$PATH"
export MAVEN_OPTS="-Xmx384m"
echo "Building on agent: $NODE_NAME"
java -version
mvn -version
git rev-parse HEAD
mvn -B -ntp clean verify
```

Publish JUnit reports from `target/surefire-reports/TEST-*.xml` and archive
`target/mini-helpdesk-*.jar`. A successful build should run on `java-agent`,
pass the three API tests, and provide a downloadable JAR. Tests use H2 and
do not need PostgreSQL credentials.

The bootstrap job is configured through the UI and persisted in the Jenkins
home volume. A version-controlled Jenkinsfile is the next planned step.

### Daily operations and persistence

```bash
docker compose --env-file jenkins/.env -f jenkins/compose.yaml --profile agent up -d
docker compose --env-file jenkins/.env -f jenkins/compose.yaml ps
docker compose --env-file jenkins/.env -f jenkins/compose.yaml logs -f agent
docker compose --env-file jenkins/.env -f jenkins/compose.yaml --profile agent down
```

The named volumes retain Jenkins configuration and credentials, agent
workspaces, and the Maven dependency cache. Do not remove these volumes when
stopping the lab. No application deployment or GitHub webhook is configured
by this Jenkins foundation.

## Git workflow

- Keep main stable.
- Use a separate branch for each change.
- Verify changes before merging.
- Use Conventional Commit messages.
- Keep credentials, backups, and generated files out of Git.
