# Minimal API (Javalin + Guice)

A JSON API ported from the ASP.NET app. No templates.

- Java 25
- Javalin
- Google Guice
- SmallRye Config
- PostgreSQL, HikariCP, jOOQ, Flyway
- bcrypt
- OpenAPI, Swagger UI
- Maven

## Requirements

Install:

- Java 25+
- Maven 3.9+
- PostgreSQL for local runs
- Docker for `mvn test`

Check versions:

```bash
java --version
mvn --version
```

## Project Structure

```text
.
├── docs/
│   ├── database-transactions.md
│   └── testing.md
├── src/main/java/com/odan/
│   ├── Main.java
│   ├── config/                         AppConfig, AppModule, AppRoutes
│   ├── application/
│   │   ├── home/
│   │   ├── health/
│   │   ├── util/validation/
│   │   └── users/
│   │       ├── createuser/
│   │       ├── findusers/
│   │       ├── getuser/
│   │       ├── updateuser/
│   │       └── deleteuser/
│   └── infrastructure/
│       ├── exception/
│       ├── logging/
│       ├── persistence/                DataSource, Flyway, TransactionFactory
│       ├── security/
│       └── table/                      UsersTable
├── src/main/resources/
│   ├── logback.xml
│   ├── META-INF/                       microprofile-config*.properties
│   └── infrastructure/
│       ├── migrations/                 {yyyyMMddHHmmss}_Init.sql
│       └── schema/                     schema.sql, not executed by Flyway
└── src/test/java/com/odan/
    ├── config/TestModule.java
    ├── testing/                        HttpTestExtension, TestClock, TestDatabase
    └── application/                    HTTP tests per slice
```

Use cases live in one folder per slice: handler, repository, and, when needed, validator, request, and response. `infrastructure` is the database, API key, errors, and logging.

## Architecture

Use cases live under `application`. Each slice folder holds its handler, repository, and, when needed, validator and request or response types. `infrastructure` holds the database, API-key check, problem details, and logging.

Routes are registered in `com.odan.config.AppRoutes`. `/api/**` requires `X-API-Key`. `/`, `/health`, `/swagger`, and `/openapi` are public.

```text
GET /
GET /api/users
GET /api/users/{id}
POST /api/users
PUT /api/users/{id}
DELETE /api/users/{id}
GET /health
GET /openapi
GET /swagger
```

Create accepts `username`, `email`, `password`, `firstName`, `lastName`, `dateOfBirth`, and `role`. The password is stored as a bcrypt `$2a$` hash with cost 12 and is never returned. List returns `id`, `username`, and `email`. Get by id returns `userId` and `userName`. Update changes `username` and `email`.

Request and response logs go to `logs/http.log`, separate from `logs/app.log`. The log line includes the full URL. `X-Forwarded-Proto` and `X-Forwarded-Host` replace the scheme and host when they are present. `X-API-Key`, `Authorization`, cookies, and JSON `password` are redacted. The logged response body is limited to 1024 bytes.

## Compile

```bash
mvn compile
```

## Run (Development)

```bash
mvn exec:java
```

Default server: `http://localhost:8080`

```bash
curl http://localhost:8080/health
curl http://localhost:8080/
curl -H "X-API-Key: $API_KEY" http://localhost:8080/api/users
```

Swagger UI: `http://localhost:8080/swagger`. OpenAPI JSON: `http://localhost:8080/openapi`.

Copy `.env.example` and export `DB_JDBC_URL`, `DB_USERNAME`, `DB_PASSWORD`, and `API_KEY` before starting. PostgreSQL must already be running.

## Build

```bash
mvn package
```

Generated file: `target/minimal-api-1.0.0.jar`

```bash
java -jar target/minimal-api-1.0.0.jar
mvn exec:java -Dsmallrye.config.profile=prod
```

## Run Tests

```bash
mvn test
```

Tests start PostgreSQL with Testcontainers and need Docker.

## Code Formatting

Formatting rules are in `spotless.xml`.

```bash
mvn spotless:check
mvn spotless:apply
```

## Dependency Injection

Handlers and repositories are created per request. `DataSource`, `Clock`, `Javalin`, and `AppConfig` are singletons. See `AppModule`.

## Configuration

Priority, highest first:

1. System properties (`-Dserver.http-port=80`)
2. Environment variables (`SERVER_HTTP_PORT=80`, `DB_JDBC_URL`, `API_KEY`)
3. `.env`
4. `microprofile-config-{profile}.properties`
5. `microprofile-config.properties`

```bash
-Dsmallrye.config.profile=prod
-Dsmallrye.config.profile=dev      # default
-Dsmallrye.config.profile=test     # set by Surefire
```

## SSL / HTTPS

The application speaks HTTP only. Terminate TLS at a reverse proxy.
