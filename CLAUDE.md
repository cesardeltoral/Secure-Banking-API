# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Java 21 Spring Boot 3.5.10 web application with PostgreSQL, Spring Security, JPA, and bean validation. Uses Lombok for boilerplate reduction.

## Build & Development Commands

```bash
# Build
./mvnw clean package

# Run the application
./mvnw spring-boot:run

# Run all tests (requires Docker for Testcontainers)
./mvnw test

# Run a single test class
./mvnw test -Dtest=DemoApplicationTests

# Run a single test method
./mvnw test -Dtest=DemoApplicationTests#contextLoads

# Clean build artifacts
./mvnw clean
```

## Architecture

- **Entry point:** `src/main/java/com/example/demo/DemoApplication.java`
- **Config:** `src/main/resources/application.properties`
- **Package structure:** `com.example.demo` — standard Spring Boot layout (controllers, services, repositories, entities go in sub-packages)

### Key Dependencies

- `spring-boot-starter-web` — REST endpoints
- `spring-boot-starter-data-jpa` + PostgreSQL — persistence
- `spring-boot-starter-security` — authentication/authorization
- `spring-boot-starter-validation` — request validation
- `lombok` — annotation-based boilerplate reduction

### Testing

Tests use **Testcontainers** with a PostgreSQL Docker container (requires Docker running). Test configuration is in `TestcontainersConfiguration.java` which provides an auto-configured PostgreSQL container. `TestDemoApplication.java` serves as a Testcontainers-aware test runner for local development.
