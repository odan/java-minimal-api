# Development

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

See [Testing](testing.md) for test setup and time control.
