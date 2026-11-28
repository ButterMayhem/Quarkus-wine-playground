# Quarkus Wine Playground

A small CRUD application built with Quarkus. It exposes REST endpoints and includes a browser-based frontend for interacting with the application.

## Technologies

- Quarkus
- RESTEasy for REST endpoints
- Hibernate ORM with Panache for persistence
- PostgreSQL
- Agroal connection pooling
- Narayana transaction management
- Angular frontend

The project demonstrates two Panache patterns: active-record operations on an entity and database operations through a separate repository.

## Requirements

- JDK 17 or newer
- PostgreSQL, or Docker to run PostgreSQL
- GraalVM is needed only if you plan to build a native executable

## Run in development mode

Start the application with Quarkus dev mode:

```bash
./mvnw quarkus:dev
