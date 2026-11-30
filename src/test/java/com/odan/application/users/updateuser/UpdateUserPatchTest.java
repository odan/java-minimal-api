package com.odan.application.users.updateuser;

import static org.junit.jupiter.api.Assertions.*;

import com.odan.infrastructure.security.PasswordHasher;
import io.javalin.json.JavalinJackson;
import io.javalin.validation.ValidationException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.jooq.tools.jdbc.MockConnection;
import org.jooq.tools.jdbc.MockExecuteContext;
import org.jooq.tools.jdbc.MockResult;
import org.junit.jupiter.api.Test;

final class UpdateUserPatchTest
{
    private final JavalinJackson json = new JavalinJackson();
    private final ArrayList<MockExecuteContext> executions = new ArrayList<>();
    private final UpdateUserRepository repository = new UpdateUserRepository(
            DSL.using(
                    new MockConnection(context -> {
                        executions.add(context);

                        return new MockResult[]{new MockResult(1)};
                    }),
                    SQLDialect.POSTGRES),
            new PasswordHasher());
    private final PasswordHasher passwords = new PasswordHasher();

    private final UpdateUserValidator validator = new UpdateUserValidator(
            repository,
            Clock.fixed(Instant.parse("2026-11-30T00:00:00Z"), ZoneOffset.UTC));

    @Test
    void omittedFieldsDoNotExecuteAnUpdate()
    {
        var request = request("{}");
        validator.validate(7L, request).throwIfInvalid();
        repository.updateUser(7L, request);

        assertNull(request.email);
        assertTrue(executions.isEmpty());
    }

    @Test
    void explicitNullFieldsDoNotExecuteAnUpdate()
    {
        var request = request("""
                {"username":null,"password":null,"email":null,"firstName":null,
                 "lastName":null,"dateOfBirth":null,"role":null}
                """);
        validator.validate(7L, request).throwIfInvalid();
        repository.updateUser(7L, request);

        assertTrue(executions.isEmpty());
    }

    @Test
    void nullFieldsAreIgnoredWhenAnotherFieldChanges()
    {
        var request = request("{\"email\":null,\"firstName\":\"Max\"}");
        validator.validate(7L, request).throwIfInvalid();
        repository.updateUser(7L, request);

        assertEquals(1, executions.size());
        assertFalse(executions.get(0).sql().contains("\"email\""));
        assertArrayEquals(new Object[]{"Max", 7L}, executions.get(0).bindings());
    }

    @Test
    void blankUsernameAndPasswordAreFieldErrors()
    {
        var request = request("{\"username\":\"\",\"password\":\"\"}");
        var exception = assertThrows(
                ValidationException.class,
                () -> validator.validate(7L, request).throwIfInvalid());

        assertEquals("Required", exception.getErrors().get("username").get(0).getMessage());
        assertEquals("Required", exception.getErrors().get("password").get(0).getMessage());
        assertTrue(executions.isEmpty());
    }

    @Test
    void blankOptionalStringsRemainValidationErrors()
    {
        var request = request("{\"email\":\" \",\"firstName\":\"\"}");
        var exception = assertThrows(
                ValidationException.class,
                () -> validator.validate(7L, request).throwIfInvalid());

        assertEquals("Required", exception.getErrors().get("email").get(0).getMessage());
        assertEquals("Required", exception.getErrors().get("firstName").get(0).getMessage());
    }

    @Test
    void onlySubmittedValuesAreUpdated()
    {
        var request = request("""
                {"email":"new@example.com","dateOfBirth":"1982-03-28","password":"securePassword123"}
                """);
        validator.validate(7L, request).throwIfInvalid();
        repository.updateUser(7L, request);

        assertEquals(LocalDate.of(1982, 3, 28), request.dateOfBirth);
        assertTrue(passwords.matches("securePassword123", (String) executions.get(0).bindings()[1]));
        assertEquals(1, executions.size());
        assertArrayEquals(
                new Object[]{"new@example.com", (String) executions.get(0).bindings()[1],
                        java.sql.Date.valueOf(request.dateOfBirth), 7L},
                executions.get(0).bindings());
        assertFalse(executions.get(0).sql().contains("\"username\""));
    }

    private UpdateUserRequest request(String body)
    {
        return json.fromJsonString(body, UpdateUserRequest.class);
    }
}
