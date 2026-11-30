# HTTP errors

- Non-validation HTTP failures MUST use Javalin `HttpResponseException` subclasses.
- `HttpResponseExceptionHandler` MUST preserve the exception status and return
  `application/problem+json` with the HTTP title and exception message as detail.
- Error handlers MUST use the shared `ProblemDetail.of(...)` factories. Optional null
  properties MUST be omitted from JSON.
- API key failures MUST return 401 with a problem body and `WWW-Authenticate: ApiKey`.
- The fallback 404 handler MUST preserve an existing response body, including a problem
  produced by `HttpResponseExceptionHandler`.
- Request field failures and missing request targets MUST use validator field errors instead.
- `AppRoutes` MUST register exception and status handlers directly through their Javalin
  interfaces. Exception-to-response mapping MUST remain in the infrastructure handlers.
- Jackson processing failures MUST return 400 validation problems with indexed field
  paths when available, otherwise `body`. Messages MUST be `Invalid value` for mapping
  errors and `Invalid JSON` for syntax errors.
- Validation problems MUST include `detail: "Validation failed"` and field errors.
- Field rules MUST throw `InputValidationException`. `InputValidationExceptionHandler`
  MUST map `br.com.fluentvalidator.context.ValidationResult` errors onto a Javalin
  `ValidationException` and delegate to `ValidationExceptionHandler`.
- Typed path and query conversion failures MUST stay Javalin `ValidationException`
  and use `ValidationExceptionHandler`.
- `UnhandledExceptionHandler` MUST log unexpected exceptions and return a generic 500
  problem. `InternalServerErrorHandler` MUST supply the fallback problem body without
  replacing an existing response body.
