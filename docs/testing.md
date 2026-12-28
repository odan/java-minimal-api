# Testing

- Use-case behavior MUST be tested through HTTP endpoints using REST Assured and `HttpTestExtension`. Agents MUST NOT add standalone unit tests for use-case repositories, validators, or mappers, or mock jOOQ/SQL execution. Infrastructure unit tests and shared HTTP test helpers MAY be used.

HTTP tests use REST Assured against the real app. `HttpTestExtension` starts PostgreSQL in Testcontainers, points the app at that database, and listens on a random port. The extension builds AppConfig from inline test values and mapping defaults. It binds the configuration and clock through Guice without changing JVM system properties. The server starts once per JVM. Later test classes reuse it.

```java
@ExtendWith(HttpTestExtension.class)
class CreateUserHttpTest
{
    @BeforeEach
    void clear()
    {
        TestDatabase.clearUsers();
    }
}
```

`mvn test` needs Docker. Do not hardcode a port. Call `/api/**` with `ApiClient.api()`, which sends `X-API-Key: test-api-key`. Truncate `users` in `@BeforeEach` when the test needs an empty table. The next id is then `1`.

## Time

Production time comes from the injected `Clock`. `AppModule` provides `Clock.systemUTC()`. Tests replace that binding with one shared `TestClock`. `CreateUserValidator` reads `clock.instant()` for the age check, so a test can move "today" without restarting the server.

Do not call `LocalDate.now()` or `Clock.systemUTC()` in application code. Those ignore `TestClock`.

## Change the time per test

Call `TestClock.set` in the test, before the request. The value is an ISO-8601 instant in UTC.

```java
@Test
void shouldRejectUnderageDateOfBirth()
{
    TestClock.set("2023-12-31T00:00:00Z");

    ApiClient.api()
            .contentType(ContentType.JSON)
            .body("""
                    {
                      "username": "kid",
                      "email": "kid@example.com",
                      "password": "securePassword123",
                      "firstName": "Kid",
                      "lastName": "Doe",
                      "dateOfBirth": "2006-01-01"
                    }
                    """)
            .when()
            .post("/api/users")
            .then()
            .statusCode(400)
            .body("errors.dateOfBirth", hasItem("Must be over 18 years old"));
}

@Test
void shouldAcceptBirthDateWhenClockMovesForward()
{
    TestClock.set("2026-11-29T00:00:00Z");

    // same dateOfBirth, now 20 years old
}
```

`TestClock.set(Instant)` does the same thing if you already have an `Instant`.

`HttpTestExtension` calls `TestClock.reset()` before and after each test. Reset puts the clock back to `2023-12-31T00:00:00Z`. A test that does not call `set` still sees that default. A test that changes the clock does not leak that instant into the next test.

Set the clock in the test method, or in `@BeforeEach` after the extension has reset it. Do not set it in `@BeforeAll`. The extension resets again before every test.

| `TestClock.set` | `dateOfBirth` | Age | Result |
| --- | --- | --- | --- |
| `2023-12-31T00:00:00Z` | `1982-03-28` | 41 | accepted |
| `2023-12-31T00:00:00Z` | `2005-12-31` | 18 | accepted |
| `2023-12-31T00:00:00Z` | `2006-01-01` | 17 | rejected |
| `2026-11-29T00:00:00Z` | `2006-01-01` | 20 | accepted |

Age is `today.year - birth.year`, then minus one when the birthday has not happened yet that year.
