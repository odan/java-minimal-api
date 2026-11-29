# Database transactions

Single statements do not need a transaction. `CreateUserRepository.insertUser` and the other repositories each borrow a connection from HikariCP, run one statement, and return the connection. PostgreSQL commits that statement on its own.

Use a transaction when two or more writes must succeed or fail together. [jOOQ transaction management](https://www.jooq.org/doc/latest/manual/sql-execution/transaction-management/) can do that with a callback, or with JDBC `commit()` / `rollback()` on a connection you hold yourself. This project uses the JDBC handle, so the `try` / `catch` decides commit and rollback.

## Handle

Inject `TransactionFactory`. Do not construct `JdbcTransactionFactory` yourself. `begin()` borrows a pooled connection, turns auto-commit off, and returns a new `Transaction`. `dsl()` is a jOOQ context bound to that connection. `commit()` and `rollback()` call the JDBC methods. `close()` rolls back if you never committed, then returns the connection to the pool.

```java
public class CreateUserHandler implements Handler
{

    private final TransactionFactory transactions;

    @Inject
    public CreateUserHandler(TransactionFactory transactions)
    {
        this.transactions = transactions;
    }

    public void handle(Context ctx)
    {
        var tx = transactions.begin();
        try {
            var users = new UsersTable();
            tx.dsl().insertInto(users).set(users.username, "ada").execute();
            tx.dsl().update(users).set(users.email, "ada@example.com").where(users.username.eq("ada")).execute();
            tx.commit();
        } catch (RuntimeException exception) {
            tx.rollback();
            throw exception;
        } finally {
            tx.close();
        }
    }
}
```

Each `begin()` is a new transaction. A second call does not join the first one.

Order:

1. `begin()` - one connection, `autoCommit = false`, jOOQ `DSLContext` on that connection.
2. Run every statement through `tx.dsl()`.
3. `commit()` - makes the writes durable.
4. On any exception, `rollback()` - undoes the writes from step 2, then rethrow.
5. `finally` - `close()`. If `commit()` never ran, `close()` rolls back before it returns the connection.

Rethrow after rollback. Swallowing the exception would hide a failed write and the API would return 200 or 204 for work that was undone.

`begin()`, `commit()`, and a failed `close()` do not throw checked `SQLException`. A failed `commit()` throws `IllegalStateException`, which the `catch` rolls back.

## Same connection, or it is not one transaction

The injected `DSLContext` takes a new pooled connection per query. Those queries are not part of `tx`.

```java
// Wrong: insert and update use two different connections.
var tx = transactions.begin();
dsl.insertInto(users).set(users.username, "ada").execute();
dsl.update(users).set(users.email, "ada@example.com").where(users.username.eq("ada")).execute();
```

Existing repositories inject that shared `DSLContext`, so calling them inside the `try` block does not enlist them. Run the statements on `tx.dsl()`, or pass `tx.dsl()` into the repository.

## What is rolled back

Only statements on `tx.dsl()`, after `begin()` and before `commit()` or `rollback()`, are undone.

- A statement that already ran on the injected `DSLContext` stays committed.
- After `commit()`, a later failure cannot undo those rows.
- A unique-index violation throws from jOOQ. The `catch` rolls back the earlier statements in the same transaction, then the exception handler returns 500.

## Why not `dsl.transaction(...)`

jOOQ's callback commits when the lambda returns and rolls back when it throws. A `try` / `catch` inside the lambda only chooses whether to rethrow. It does not call `commit()` or `rollback()` itself.

```java
dsl.transaction(configuration -> {
    var tx = configuration.dsl();
    tx.insertInto(users).set(users.username, "ada").execute();
    // return = commit, throw = rollback
});
```

That is the other API on the same jOOQ page. This project does not use it. Inject `TransactionFactory` and keep the `try` / `catch` above.
