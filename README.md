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

Planned:

- Docker and Docker Compose
- Jenkins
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

## Git workflow

- Keep main stable.
- Use a separate branch for each change.
- Verify changes before merging.
- Use Conventional Commit messages.
- Keep credentials, backups, and generated files out of Git.