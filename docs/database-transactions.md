# Database transactions

This project uses jOOQ-managed transactions through
`com.odan.infrastructure.persistence.TransactionRunner`. Handlers own the use-case boundary; repositories execute
queries with the transactional `DSLContext` supplied by the handler. Guice binds the runner in `AppModule`.

- Handlers MUST inject `TransactionRunner` for multiple database operations that must succeed or fail together. MUST NOT add explicit transactions for a use case that always performs one database operation.
- Transactional repository methods MUST accept and use the callback's `DSLContext transaction`; queries on the injected context do not automatically join it.
- Related primary and optional writes MUST share one callback, even when an optional write is skipped. Handlers MUST NOT duplicate the primary write in separate transactional and non-transactional branches only to avoid a single-operation transaction.
- Transaction callbacks MUST NOT catch or swallow exceptions; exceptions MUST propagate so jOOQ can roll back. Normal completion commits.
- Handlers using `TransactionRunner` MUST log failures at ERROR around `execute` with operation context and rethrow. MUST leave stack traces to the global exception handler and MUST NOT claim rollback succeeded.
- Handlers MUST set successful HTTP responses after `execute` returns. MUST NOT manually commit, roll back, or close transaction connections.

## When to use a transaction

Use a transaction when multiple database operations must succeed or fail together, such as updating a user and replacing
related rows. Keep the primary write and optional related writes in one callback, even if an optional write is skipped.
Do not add an explicit transaction to a use case that always performs one database operation. Existing user CRUD handlers
perform single writes and keep their current behavior.

Validate and prepare inputs before starting the transaction. Reads that must participate in the transaction must use
the supplied context as well. Keep network calls and unrelated work outside the transaction.

## Commit, rollback, and cleanup

`TransactionRunner.execute(...)` delegates to jOOQ's `transactionResult(...)`:

1. jOOQ starts a transaction and the runner supplies its transactional `DSLContext` to the callback.
2. When the callback returns normally, jOOQ attempts commit.
3. When an exception escapes the callback, jOOQ attempts rollback.
4. jOOQ manages cleanup; callers do not call JDBC `commit()`, `rollback()`, or `close()`.

Never swallow exceptions inside the callback. Returning normally after catching a failure can cause jOOQ to attempt
commit. Catch around `execute(...)` in the handler, log operation context at ERROR, and rethrow the original exception.
Only set the successful HTTP response after `execute(...)` returns.

Log that the operation failed, not that rollback succeeded. The failure may occur during setup, statement execution,
commit, or rollback; the catch does not prove rollback completed. `UnhandledExceptionHandler` logs the full stack trace and
returns 500 problem details. The handler log supplies context without duplicating the stack trace. Do not log passwords,
tokens, or whole request bodies.

## Handler example: two related writes

The following illustrative handler assumes a use case that updates a user's email and role atomically. It is not an
additional endpoint. Its request, validator, and repository methods belong to that use-case slice. Imports include
`TransactionRunner`, `Inject`, `Context`, `Handler`, `Logger`, and `LoggerFactory`.

```java
public final class UpdateUserAccessHandler implements Handler
{
    private static final Logger log = LoggerFactory.getLogger(UpdateUserAccessHandler.class);

    private final UpdateUserAccessValidator validator;
    private final UpdateUserAccessRepository repository;
    private final TransactionRunner transactionRunner;

    @Inject
    public UpdateUserAccessHandler(
        UpdateUserAccessValidator validator,
        UpdateUserAccessRepository repository,
        TransactionRunner transactionRunner)
    {
        this.validator = validator;
        this.repository = repository;
        this.transactionRunner = transactionRunner;
    }

    public void handle(Context ctx)
    {
        var request = ctx.bodyAsClass(UpdateUserAccessRequest.class);
        request.id = ctx.pathParamAsClass("id", Integer.class).get();
        validator.validate(request);

        try
        {
            transactionRunner.execute(transaction ->
            {
                repository.updateEmail(transaction, request.id, request.email);
                repository.updateRole(transaction, request.id, request.role);

                return null;
            });
        }
        catch (RuntimeException exception)
        {
            log.error("Failed to update user access in database transaction, id={}", request.id);

            throw exception;
        }

        ctx.status(204);
    }
}
```

In a real use case, prefer one SQL update when it meets the requirement. The two writes above demonstrate the boundary.
Returning `null` is appropriate when no callback result is needed: `execute` accepts a `Function<DSLContext, T>`.

## Handler example: return a result and write optional related data

For a use case with a parent insert and optional related rows, use one callback. This excerpt assumes injected dependencies
and a logger as in the first example. The named methods and request fields illustrate a future use case; they do not
exist in the current CRUD repositories.

```java
public void handle(Context ctx)
{
    var request = ctx.bodyAsClass(CreateUserWithPreferencesRequest.class);
    validator.validate(request);

    Integer userId;
    try
    {
        userId = transactionRunner.execute(transaction ->
        {
            var createdId = repository.insertUser(transaction, request.username, request.email);
            if (request.preferences != null)
            {
                repository.insertPreferences(transaction, createdId, request.preferences);
            }

            return createdId;
        });
    }
    catch (RuntimeException exception)
    {
        log.error("Failed to create user with preferences in database transaction");

        throw exception;
    }

    ctx.header("Location", "/api/users/" + userId);
    var response = new CreateUserResponse();
    response.userId = userId;
    ctx.status(201).json(response);
}
```

## Repository participation

Pass the callback's `transaction` to every participating repository method and use it for every query:

```java
public void updateEmail(DSLContext transaction, int userId, String email)
{
    var users = new UsersTable();
    transaction.update(users)
        .set(users.email, email)
        .where(users.id.eq(userId))
        .execute();
}
```

Existing repositories use an injected pooled `DSLContext`. Calling those methods inside a callback does not automatically
enlist them. Add transaction-aware methods when needed; do not simply wrap existing methods that still query through
the injected context. Do not start a separate transaction on that injected context to extend the current transaction.

A read or response failure after commit cannot undo committed writes. If a read must share the transaction, execute it
with the callback's context before returning. Transactions also do not automatically prevent lookup-then-insert races:
use appropriate database constraints, conflict handling, or locks for the use case.

