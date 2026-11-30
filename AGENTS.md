# Agents Guide

JSON API. No templates, no static files, no service layer.

## Documentation

- Agents MUST NOT modify `AGENTS.md` unless explicitly requested by the user.
- Agents MUST document project-specific rules and design decisions in Markdown files under `docs/`.

## Architecture

`application` holds use cases. `infrastructure` holds adapters. `config` and `Main` wire them.

```
application/<slice>/
  Handler -> Repository
         -> Validator
```

Handlers implement `io.javalin.http.Handler` and own the use-case logic, including mapping a row to a response. Repositories run jOOQ. Slices are independent. Do not add a shared `UserService` or `handler/`, `dto/`, or `mapper/` subpackages.

Register routes in `AppRoutes.register()` via `of(Handler.class)`. That creates a new handler per request. Do not bind handlers as singletons. `DataSource`, `Clock`, `Javalin`, and `AppConfig` are singletons.

Javalin's `ValidationException` becomes 400 problem details. `NotFoundException` and unknown paths become 404 problem details. Any other exception becomes 500 problem details.

Flyway runs `migrations` before the server listens. `schema/schema.sql` is the canonical schema and is not executed.


## Security

- Agents MUST NOT read `.env` files.


## Transactions

- See `docs/database-transactions.md`

## Input validation

- Agents MUST follow [Input validation](docs/input-validation.md).
