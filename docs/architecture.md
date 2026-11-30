# Architecture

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


Request and response logs go to `logs/http.log`, separate from `logs/app.log`. The log line includes the full URL. `X-Forwarded-Proto` and `X-Forwarded-Host` replace the scheme and host when they are present. `X-API-Key`, `Authorization`, cookies, and JSON `password` are redacted. The logged response body is limited to 1024 bytes.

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
│       ├── persistence/                DataSource, Flyway, TransactionRunner
│       ├── security/
│       └── table/                      UsersTable
├── src/main/resources/
│   ├── logback.xml
│   ├── META-INF/                       microprofile-config*.properties
│   ├── migrations/                     {yyyyMMddHHmmss}_Init.sql
│   └── schema/                         schema.sql, not executed by Flyway
└── src/test/java/com/odan/
    ├── config/TestModule.java
    ├── testing/                        HttpTestExtension, TestClock, TestDatabase
    └── application/                    HTTP tests per slice
```

Use cases live in one folder per slice: handler, repository, and, when needed, validator, request, and response. `infrastructure` is the database, API key, errors, and logging.

## Dependency Injection

Handlers and repositories are created per request. `DataSource`, `Clock`, `Javalin`, and `AppConfig` are singletons. See `AppModule`.

## Related documentation

- [Input validation](input-validation.md)
- [Database transactions](database-transactions.md)
