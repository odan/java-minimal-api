# Input validation

Injected use-case validators return `ValidationResult`. Handlers assemble a typed request,
then call `validator.validate(request).throwIfInvalid()`. Pass path IDs separately from the body DTO, as in `validator.validate(id, request).throwIfInvalid()`.

```java
var result = new ValidationResult();
result.field("username", request.username).notNull().notBlank()
    .check(username -> username.length() < 3, "Must contain at least 3 characters");
result.field("email", request.email).notBlank()
    .check(email -> !Emails.isValid(email), "Must be a valid email address");
return result;
```

A check predicate describes a failure. Each field stops at its first error; null optional
values skip checks, while independent fields continue. Required, format, and database
checks belong in the same chain. Failures become HTTP 400 problem details with
`errors: { "field": ["message"] }`. Shared fluent helpers live in
`infrastructure.validation`. Collections support `collection(...).each(...)` and indexed
nested paths such as `items[0].name`.
