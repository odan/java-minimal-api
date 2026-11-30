# Agents Guide

Reference for AI coding agents.

## Agents.md rules

- Agents MUST NOT modify `AGENTS.md` unless explicitly requested by the user.
- MUST keep this file compact and AI-scannable.
- MUST edit existing rules when intent is unchanged; MUST NOT duplicate guidance across sections.
- New rules go in the most specific section. Examples only when they remove ambiguity.
- Wording MUST use `MUST` / `MUST NOT` / `SHOULD` / `MAY`.
- AGENTS.md file MUST use ASCII only (no Unicode arrows, dashes, or symbols).
- Any general rule or design decision recognized during work MUST be captured in this file.
- Agents MUST document project-specific rules and design decisions in Markdown files under `docs/`.

## Technology

- Javalin, Google Guice, PostgreSQL, HikariCP, jOOQ, SmallRye Config, Handlebars.
- Azure AD OpenID Connect code flow with Servlet/Jetty `HttpSession`.
- Alpine.js and Tabler CSS/JS.
- Build: Maven + Spotless.

## Design Principles

- **Single Responsibility:** Each class MUST have exactly one reason to change.
- **Feature-first:** Each use case MUST live in `application/<feature>/<usecase>/`.
- **KISS:** Prefer the simplest solution that meets the current need. MUST NOT add indirection, abstraction, or configurability without a concrete requirement.
- **YAGNI:** MUST implement only what is needed now. MUST NOT add unused parameters, dead code paths, speculative features, or "just in case" types/layers.
- **DRY:** MUST NOT duplicate logic, data, or structure. Shared behavior MUST be extracted to a common location.

## Architecture

```text
src/main/java/com/<example>/
|-- App.java
|-- application/
|   `-- <feature>/          # Module / capability (order, invoice, company)
|       `-- <usecase>/      # Use case / Handler, Request, Response, Validator, Mapper, Repository
|-- config/
|   |-- AppModule.java
|   `-- AppRoutes.java
`-- infrastructure/
    |-- auth/
    |-- database/
    |-- exception/
    |-- table/
    `-- template/
```

### Dependencies (strict)

- Features MAY import `infrastructure/` only (not other features).
- handler -> dto, domain, mapper, repository
- repository -> domain, infrastructure`
- infrastructure -> feature-neutral shared code only. Business utilities MUST live in `application/`.
- Feature-level shared classes MAY exist under `application/<feature>/` when shared only within that feature (e.g. `type/`). MUST NOT be imported by other features.
- Each use case owns its own handler, domain, DTOs, mapper, and repository unless a feature-level shared type applies.

### Handler

HTTP adapter and use case owner. MUST implement `io.javalin.http.Handler`.

Flow: assemble request -> validate -> [map request to domain] -> business logic -> [map response].

- Handlers MUST NOT perform input validation (null body, field rules, path/query IDs, existence, uniqueness, in-use).
- Every API handler with body, path, or query input (including delete) MUST use an injected validator.
- Validator classes MUST be called from handler only, never from repository.
- If a validator needs external dependencies (e.g. database), it MUST NOT be static and MUST be injected into the handler.
- `Handler.handle` MUST NOT use `@Override`.
- Request bodies MUST use `ctx.bodyAsClass(TypedRequest.class)` with a use-case-specific Request DTO; `Map.class` MUST NOT be used.
- Handlers MUST NOT map requests to repository input objects, including field copying, default values, normalization, or derived fields; they MUST call the mapper's request-to-domain method.
- Handlers MUST NOT resolve string codelist codes to type IDs; the mapper owns that.
- Handlers MUST delegate request conversion to a dedicated mapper or factory when mapping involves multiple fields, defaults, normalization, or derived values.
- Handlers MUST contain business rules.
- When calling a repository method that takes a mapped input/query object, handlers MUST pass that object whole; they MUST NOT expand it into positional parameters. A single raw request field MAY be passed directly without a mapper.
- Handlers MAY branch on mapped query flags or fields to choose among repository methods.
- Handlers MAY orchestrate multiple related public repository reads (e.g. load entity then load child collection) and assemble the domain object.
- MUST NOT return domain entities - map to action-specific Response DTOs
- Operations returning empty status codes (e.g. delete, update) SHOULD use `ctx.status(code)` without response body
- Handlers MUST NOT catch `DataAccessException` for uniqueness or similar; pre-check in the validator.
- Transaction usage: see Database.

### Repository

- MAY have one or more classes per use case. Returns domain objects.
- SHOULD NOT use interface + impl pattern.
- Each public repository method MUST perform either (a) one or more related writes of one kind (insert, update, or delete), or (b) one or more related selects that belong together as a single read. MUST NOT mix write kinds or mix writes with selects in the same public method.
- Related parent/child reads MAY be separate public methods when the handler assembles them; they MAY also be one public method that runs multiple selects. Prefer the simpler split when both call sites do not always need every part.
- Update and delete methods MUST return `void`.
- Insert MAY return only the generated id (or void). MUST NOT load and return the full row/entity from a follow-up select inside the same method. A handler that needs the created entity after insert MUST call a separate public read method.
- Collection SELECT queries MUST NOT execute per-row queries inside loops (N+1). MUST batch related reads using `IN` clauses or joins.
- MUST use dedicated `existsXxx(...)` methods that return `boolean` to check for existence. MUST NOT use finder methods (e.g. `findById`) to check for existence.
- MUST be bound unscoped (no `.in(Scopes.SINGLETON)` in `AppModule`).
- DB access, jOOQ and transactions: see Database.
- When a repository operation requires more than 3 related values, MUST group them into a dedicated input object instead of passing positional parameters. The input MAY be a mutable domain class or an immutable record.
- Infrastructure-specific values (transactional `DSLContext`, connections) MUST remain separate parameters alongside the input object.
- MUST NOT accept request DTOs directly; input objects MUST be created by the mapper in the application layer.
- Input object fields MUST use domain-specific names, not raw request field names.

### Mapper

- Owns request <-> domain <-> response mapping for the use case.
- Request -> repository input: MUST provide a domain-specific `toXxxx(...)` method named after the input type that produces the input object passed to the repository. MUST include field copy, empty-value defaults, and derived fields computed from the request or other inputs passed to the mapper.
- Mapper MUST resolve codelist strings into numeric fields. Optional blank/missing codes MUST map to null.
- The mapped input object MUST be passed whole to the repository method that accepts it; handlers MUST NOT expand it into positional parameters. Handlers MAY still read mapped fields for branching or orchestration (see Handler).
- Domain -> response: MUST provide `toResponse(...)` when returning a body. MUST map domain objects directly to response DTOs.
- Handler MUST call each mapping direction at most once; MUST NOT re-apply mapping helpers in the handler.
- For complex mappings, use a separate Mapper class per use case.
- For simple 1:1 field copy with no defaults/derived fields, MAY inline in handler or response DTO.
- For operations with no request->domain assembly and empty status codes, mapper MAY be omitted.
- MUST NOT be shared across use cases.
- Mappers MAY perform structural conversion, input normalization, derived-field computation (including external library calls and default-value constants), and use-case utility methods that support mapping. MUST NOT contain business logic that determines application behavior.
- Null-only defaults MUST use `Objects.requireNonNullElse(value, defaultValue)`. Note: it does not treat empty string as missing.
- Defaults for codelist/country fields MUST use type constants, never string literals.

### Domain

- Domain classes live in their use case package. A class MAY serve multiple roles within its use case (e.g. write input and read model). MUST NOT be shared across use cases.

### Type constants

- Codelist/status constants MUST live in `application/<feature>/type/`.
- Numeric type constants MUST use the primary key from the type table.
- String code constants MUST live in the same type class. MUST NOT scatter string literals in mappers/handlers/validators.
- Type class MUST expose bidirectional name/id lookup via maps and lookup helpers as needed. MUST NOT use long if-else or switch chains for fixed codelist mapping.
- Domain, repository input/query objects, and persistence filters MUST use type ids only; no filter by name column when FK id exists.
- Request mapping and validation MUST resolve fixed codelist name-to-id via type constants (MUST NOT add a repository or DB lookup only for that).
- Read paths MAY join type/codelist tables to load display fields (name, description) with the entity. Mappers MAY also use type constants when a join is unnecessary.

### DTO

- Request DTOs MUST match the HTTP/JSON client contract (field names and types the client sends). Domain/DB field names MAY differ; handler or mapper resolves.
- Response DTOs MUST match what the client reads.
- Changing request/response field names or types MUST update matching frontend templates in the same change.
- Response DTOs MAY be omitted when returning empty status codes
- Collection/list JSON responses MUST be an object with a named root field (never a bare JSON array).
  Example: `{ "users": [ ... ] }`, not `[ ... ]`.
- Root field name MUST be the plural resource name.
- Empty collections MUST still use the root field: `{ "users": [] }` (not `{}`, `null`, or a bare array).
- Single-resource responses (get/create/update body) MUST remain a bare object - no list envelope.
- Nested collections inside a single resource are fine.

## DI and Routing

- DI: `AppModule` (`@Provides` for `Javalin`, `Handlebars`, `AppConfig`). Injector created in `App.main()`.
- Routes: `AppRoutes.register()`. Resolve handlers via injector `of()` (new instance per request).

Add a route:

1. Handler in use case
2. Repository in use case
3. Wire in `AppModule.configure()`
4. Register in `AppRoutes.register()`

## HTTP

- JSON: `ctx.json(responseDto)`
- Collection endpoints MUST return a wrapped object (see DTO), never a top-level JSON array.
- Empty body: `ctx.status(code)` for operations that return no data
- PATCH MUST represent partial updates; PUT MUST represent full replacement.
- Successful delete and update operations returning no data SHOULD use `204 No Content`.
- POST create/upsert handlers MUST return `201 Created`, including when an existing row is updated.
- Views MUST use template files via `ctx.render("template.hbs")`; handlers MUST NOT contain HTML strings.
- Status: `ctx.status(...)` before body
- Input and not-found failures for request targets MUST use Javalin `ValidationException` -> 400 + `ProblemDetail.errors`.
- Non-validation HTTP errors MAY throw Javalin `HttpResponseException` subclasses (`UnauthorizedResponse`, `ServiceUnavailableResponse`, etc.) -> mapped to `ProblemDetail`.
- Exception- and error-status-to-`ProblemDetail` mapping MUST live in dedicated `infrastructure/exception/` handlers; `AppRoutes` MUST only register them.
- Handlers MUST NOT use `BadRequestResponse` for input problems.
- ProblemDetail: `of(status, title, detail)` or `of(status, detail)` (auto-derives title)

## Validation

- Validators MUST return `infrastructure.validation.ValidationResult`.
- Handlers MUST call `validator.validate(request).throwIfInvalid()`.
- Handlers MUST copy path/query params onto the request. Unknown query keys MAY be ignored.
- Numeric path/query fields SHOULD use typed DTO fields and Javalin typed parameter conversion. Handlers MUST NOT manually parse or validate path/query values.
- Validators MUST validate the complete request object (body + path/query fields).
- After `throwIfInvalid`, handlers MAY convert validated strings to numbers without error handling.
- Shared string validation patterns SHOULD live in `infrastructure.validation.ValidationPatterns`.
- Shared generic messages MUST live in `ValidationMessages`.
- Required fields MUST use `ValidationMessages.REQUIRED` by default. Field-specific required messages MAY be passed to `.notNull(message)`, `.notBlank(message)`, or `.notEmptyCollection(message)`. Not-found for the request target MUST use `ValidationMessages.NOT_FOUND`. Positive integer shape MUST use `ValidationMessages.MUST_BE_POSITIVE_INTEGER`.
- Domain- or field-specific messages MUST be string literals in the validator. MUST NOT add those strings as constants on `ValidationMessages`.
- Required null values MUST fail with `ValidationMessages.REQUIRED` through `.notNull()`. Empty collections MUST fail through `.notEmptyCollection()`.
- Required strings MUST start with `.notNull().notBlank()` so null, empty, and whitespace-only values fail with `ValidationMessages.REQUIRED`.
- Present-optional strings MUST use `.notBlank()` so whitespace-only values fail with `ValidationMessages.REQUIRED`; absent null values MUST remain valid. The frontend MUST send `null` instead of `""` for absent optional values. Do not normalize empty strings to null in the backend.
- `.notBlank()` MUST return an `Invalid type` field error for non-string values; it MUST NOT throw a type exception.
- Fixed string codelists MUST expose their allowed names from the type class and validate membership after the required check.
- Each field MUST use separate validation steps: first required (null/blank/empty), then shape/format, then domain/business checks (known value, exists, unique, in-use). MUST NOT combine required and detailed checks into one predicate or one message.
- Validators MUST collect errors across all independent fields and return only the first failed dependent check for each field.
- Validators MUST declare each field once with `result.field("fieldName", value)` and chain dependent checks with `.check(...)` in validation order.
- Collection fields MUST use `result.collection("fieldName", values)` and `.each(...)` for element-level checks.
- Element errors MUST use indexed paths (`items[2]` or `items[2].quantity`). Validation MUST continue across elements but stop after the first failed check for each element.
- Object elements MUST declare nested fields with `element.field("property", item -> item.property)`; scalar elements MAY use `element.check(...)` directly.
- Collection-wide checks MUST run only when collection and element validation succeeded; their errors MUST use the collection field name.
- A field chain MUST stop after its first failure. Checks on a null optional value MUST be skipped.
- Validator predicates MUST use explicit lambdas; MUST NOT use method-reference syntax.
- Validators MUST be called from handler only, never from repository.
- Validators MUST be injected into handlers and MUST NOT expose static methods.
- Validators MAY query the database (exists, unique, in-use) and MUST express failures as field errors through `ValidationResult` only.
- Not-found for the request target MUST be a validator field error with `ValidationMessages.NOT_FOUND` (not `NotFoundResponse`).
- Input validation errors MUST appear in `ProblemDetail.errors` field.
- Frontend forms MUST set top alert text from `ProblemDetail.detail` only (not joined field messages).
- Frontend forms MUST assign `fieldErrors = ProblemDetail.errors` (same `Map<field, string[]>` shape) and show `fieldErrors[field][0]` under the matching input with invalid state. Indexed paths MUST map to the matching repeated input.
- Frontend forms MUST NOT run client-side required/format pre-checks before submit; server validators own input rules.
- Handlers MUST use typed Request DTOs - `ctx.bodyAsClass(Map.class)` is forbidden.

## Code Style

- All classes MUST be `final` unless designed for inheritance.
- Java records MUST NOT be used for DTOs, domain objects, or other mutable types. DTOs MUST be final classes with public fields (no constructors, no getters). Records MAY be used for immutable repository input objects.
- Domain class names MUST use domain-specific terms per use case.
- Logger fields MUST be named `logger`, not uppercase constants such as `LOGGER`.
- Local variables MUST use `var` when the type is obvious from the initializer. MUST NOT use `var` for fields, method parameters, or when the initializer is null / type is unclear. Raw diamond collections with `var` MUST include type args (`new ArrayList<String>()`). Array initializers MUST use `new T[]{...}` (or an explicit type).
- Local variable names MUST be descriptive of the value (not the type). MUST NOT use vague names or unnecessary abbreviations. Widely understood short forms MAY be used (`id`, `url`, `http`). Names SHOULD match scope size (short loop indices `i`/`j` MAY stay; longer scopes need fuller names). Boolean names SHOULD be positive (`isValid`, `hasAccess`, `canRetry`). Include units when useful (`timeoutSeconds`).
- Comparisons MUST place the evaluated value before the constant; MUST NOT use Yoda-style conditions.
- English only (code, comments, identifiers, docs). User-facing presentation strings MAY use a product locale.
- 4 spaces, no tabs; 120 char max line width.
- Type/member braces: next line. Control-flow braces: next line.
- Imports sorted, unused removed. Files end with newline.
- MUST add a blank line before a return statement when it follows another statement in the same block.
- Logical code groups MUST be separated by newline.
- Methods SHOULD use early returns to reduce nesting.

## Database

### Schema

- Table names MUST be specific domain nouns (e.g. `user_status_types`, not vague `statuses`).
- Every table MUST have `created_at TIMESTAMPTZ NOT NULL DEFAULT now()` and nullable `updated_at TIMESTAMPTZ`. Inserts MUST omit both; update paths MUST set `updated_at` when they change a row.
- Every table MUST have `id BIGINT PRIMARY KEY GENERATED BY DEFAULT AS IDENTITY`.
- FK columns MUST be named `<referenced_table_singular>_id` (e.g. `user_status_type_id` referencing `user_status_types`).
- FK columns MUST have an index.
- Status and type fields MUST reference a type/codelist table via FK. MUST NOT store string literals inline.
- Entity and foreign-key IDs MUST use `long`/`Long` in Java and `Field<Long>` (`BIGINT`) in jOOQ tables.
- MUST NOT cast IDs between `int` and `long` at repository boundaries.
- Instant: DB `timestamptz` -> Java `OffsetDateTime` -> JSON ISO-8601 (`...Z`).
- Date only: DB `date` -> Java `LocalDate` -> JSON `yyyy-MM-dd`.
- MUST NOT use `LocalDateTime` for `timestamptz`.
- MUST NOT append `Z` to a local datetime. MUST NOT serialize Jackson epoch seconds.
- Inserts MUST omit `created_at` when the column has `DEFAULT now()`.
- API/JSON field names MAY stay shorter than DB column names when the client contract is stable.

### Migrations

- Path: `src/main/resources/db/migration/`
- Name: `yyyyMMddHHmmss_description.sql`
- Tracked in `schema_migrations` (applied at startup).
- Schema change MUST add a migration file.
- Schema or seed change MUST update `src/main/resources/db/schema.sql` in the same change.

### jOOQ

- Table classes live in `infrastructure/table/`.
- jOOQ table classes MUST use `Table` suffix and match the DB table name (e.g. `UserStatusTypesTable` for `note_status_types`).
- Repositories that own a table SHOULD use the same domain name (e.g. `UserStatusTypeRepository`).
- Repositories MUST use `DSLContext` and `infrastructure.tables`.
- MUST use parameterized jOOQ queries (no string-concat SQL with untrusted input).
- `DSLContext` locals/fields/params MUST be named `database` (or `transaction` when it is the transactional context from `TransactionRunner`).

### Transactions

- Handlers MAY inject `TransactionRunner` when a use case performs multiple DB operations that must succeed or fail together.
- Prefer one transaction around a primary write plus optional follow-up writes, even if a follow-up is skipped at runtime - MUST NOT duplicate the primary write in separate tx/non-tx branches only to avoid a single-op transaction.
- MUST NOT open a transaction for a use case that always performs exactly one DB operation.
- The transaction callback MUST NOT catch or swallow exceptions; they MUST propagate so jOOQ rolls back the transaction.
- Handlers using TransactionRunner MUST log failures at ERROR around execute with operation context and rethrow. MUST leave stack traces to the global exception handler and MUST NOT claim rollback succeeded.
- Methods used inside a handler transaction MUST accept and use the transactional `DSLContext`.

```java
var id = transactionRunner.execute(transaction -> {
    var createdId = userRepository.add(transaction, request);
    auditLogRepository.add(transaction, createdId);
    return createdId;
});
```

```java
var id = transactionRunner.execute(transaction -> {
    var createdId = repository.add(transaction, ...);
    if (conditionTrue)
    {
        repository.addOther(transaction, value1);
    }
    return createdId;
});
```

## Testing

- Before finish: `mvn spotless:apply` and `mvn clean compile`.
- Integration: REST Assured; bootstrap: `HttpTestExtension` + Awaitility.
- Profile: `smallrye.config.profile=test`. Port: dynamic (do not hardcode).
- Optional overrides: `TestModule`.

```bash
mvn test
mvn verify
```

## Configuration

Priority (highest first):

1. System properties (`-Dkey=value`)
2. Environment variables
3. `.env` (does not override existing system properties)
4. `META-INF/microprofile-config-{profile}.properties`
5. `META-INF/microprofile-config.properties`

Profile: `smallrye.config.profile` (`dev` default, `test` in Surefire).

## Build

- Dependency versions MUST use Maven properties (`<properties>`), not inline version tags.

## Commands

```bash
mvn compile
mvn exec:java
mvn spotless:apply
mvn spotless:check
mvn test
mvn package
mvn verify
```

## Security

- Agents MUST NOT read `.env` files.