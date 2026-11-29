# Agents Guide

JSON API. No templates, no static files, no service layer.

## Architecture

`application` holds use cases. `infrastructure` holds adapters. `config` and `Main` wire them.

```
application/<slice>/
  Handler -> Repository
         -> Validator   (writes only)
```

Handlers implement `io.javalin.http.Handler` and own the use-case logic, including mapping a row to a response. Repositories run jOOQ. Slices are independent. Do not add a shared `UserService` or `handler/`, `dto/`, or `mapper/` subpackages.

Register routes in `AppRoutes.register()` via `of(Handler.class)`. That creates a new handler per request. Do not bind handlers as singletons. `DataSource`, `Clock`, `Javalin`, and `AppConfig` are singletons.

Javalin's `ValidationException` becomes 400 problem details. Any other exception becomes 500 problem details. Unknown paths and explicit 404s have an empty body.

Flyway runs `infrastructure/migrations` before the server listens. `infrastructure/schema/schema.sql` is the canonical schema and is not executed. `TransactionFactory.begin()` returns a `Transaction` whose `dsl()` shares one connection. The caller commits or rolls back in `try` / `catch`. See `docs/database-transactions.md`.

## Naming

- Packages are lowercase: `application.users.createuser`, `infrastructure.table`.
- Classes are PascalCase: `UsersTable`, `CreateUserHandler`.
- Table fields are lowerCamelCase: `id`, `username`, `createdAt`. Do not generate `USERS` or `ID`.
- SQL identifiers stay lowercase snake_case: `users`, `created_at`.
- Migration files are `{yyyyMMddHHmmss}_Init.sql`, not `V1__...`.
- Flyway journal table is `schema_migrations`.

## Security

- `/api/**` requires `X-API-Key`. Check it once in the `before` handler. Do not repeat it in each slice.
- Missing or wrong key is 401, empty body, `WWW-Authenticate: ApiKey`. Compare keys in constant time.
- HTTP access logs use Javalin's `RequestLogger` and include bodies and headers. Redact `X-API-Key`, `Authorization`, cookies, and JSON `password`.
- Do not return `password` or other request-only fields. Create stores only `username`.
- 500 responses must not include the exception message.
