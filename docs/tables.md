# jOOQ tables

Use this when adding a database table or writing a repository query.

Shared jOOQ table instances live on `com.odan.infrastructure.table.Tables`. A table class describes columns. `Tables` holds the one shared instance of each table. Repositories MUST read that instance from `Tables`.

## Use a table

```java
import com.odan.infrastructure.table.Tables;

var users = Tables.Users;

database.select(users.id, users.username)
        .from(users)
        .where(users.id.eq(id))
        .fetchOne();
```

- Repositories MUST take the shared instance from `Tables`. MUST NOT call `new UsersTable()` or any other table constructor.
- Assign the instance to a local named for the row set (`users`, `orders`). Use that local for columns and for `from`, `update`, `insertInto`, and `deleteFrom`.
- `Tables` is a static holder. MUST NOT bind it in Guice and MUST NOT inject it.
- The shared instance is immutable metadata. Reuse it for every query. An alias is the only reason to create another instance, and `as` does that.

## Add a table

1. Add the table class in `infrastructure/table/`. The class name MUST be the database table name in UpperCamelCase plus the `Table` suffix. `orders` becomes `OrdersTable`. `user_status_types` becomes `UserStatusTypesTable`.
2. Extend `TableImpl<Record>`. Declare one `public final TableField` per column. Java field names MUST be camelCase. The jOOQ name MUST be the SQL column name: `first_name` is `firstName` created with `DSL.name("first_name")`.
3. The no-arg constructor MUST be package-private. It MUST delegate to the alias constructor with `DSL.name("<table>")` and a null aliased table.
4. The alias constructor MUST be private. Override `as(String)` and `as(Name)` so each returns a new instance of the same table class.
5. Add one field on `Tables`: `public static final OrdersTable Orders = new OrdersTable();`. The field name MUST be UpperCamelCase and MUST be the table class name without the `Table` suffix.
6. `Tables` MUST stay `final` with a private constructor. Add only the new field. MUST NOT add query methods to `Tables` or to the table class.

## Aliases

Call `as` on the shared instance when the same table appears more than once. Each call returns a new table. Use that value for the columns and for `from` or `join`. `Tables.Users` stays unaliased.

This finds other accounts that share an email. `account` and `match` are both `users`:

```java
var account = Tables.Users.as("account");
var match = Tables.Users.as("match");

return database.select(account.id, account.username)
        .from(account)
        .join(match)
        .on(match.email.eq(account.email).and(match.id.ne(account.id)))
        .where(account.id.eq(id))
        .fetch();
```

```sql
select "account"."id", "account"."username"
from "users" as "account"
join "users" as "match"
  on "match"."email" = "account"."email"
 and "match"."id" <> "account"."id"
where "account"."id" = ?
```

A single alias is the same call. Use one local for every column in that query:

```java
var users = Tables.Users.as("u");

database.select(users.id, users.username)
        .from(users)
        .where(users.id.eq(id))
        .fetchOne();
```

MUST NOT store an aliased instance on `Tables`.

## Do not

- MUST NOT construct a table class from a repository, handler, validator, mapper, or test.
- MUST NOT put the shared instance on the table class (`UsersTable.Users`). It lives on `Tables`.
- MUST NOT make the no-arg table constructor public.
