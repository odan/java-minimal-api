package com.odan.application.users.updateuser;

import com.google.inject.Inject;
import com.odan.application.util.validation.Emails;
import com.odan.infrastructure.validation.ValidationResult;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

public final class UpdateUserValidator
{

    private final UpdateUserRepository repository;

    private final Clock clock;

    @Inject
    public UpdateUserValidator(UpdateUserRepository repository, Clock clock)
    {
        this.repository = repository;
        this.clock = clock;
    }

    public ValidationResult validate(long id, UpdateUserRequest request)
    {
        var result = new ValidationResult();

        result.field("id", id).notNull().positive();

        result.field("username", request.username)
                .notNull()
                .notBlank()
                .check(
                        username -> username.length() < 3 || username.length() > 45,
                        "Username must be between 3 and 45 characters.")
                .check(username -> repository.existsUsername(username.strip(), id), "Username already taken");

        result.field("email", request.email)
                .notBlank()
                .check(email -> !Emails.isValid(email), "E-Mail must be a valid email address.");

        result.field("password", request.password)
                .notBlank()
                .check(password -> password.length() < 8, "Password must be at least 8 characters long.");

        result.field("firstName", request.firstName)
                .notBlank();

        result.field("lastName", request.lastName)
                .notBlank();

        result.field("role", request.role)
                .notBlank();

        result.field("dateOfBirth", request.dateOfBirth)
                .check(birthDate -> age(birthDate) < 18, "Must be over 18 years old");

        return result;
    }

    private int age(LocalDate birthDate)
    {
        var today = LocalDateTime.ofInstant(clock.instant(), ZoneOffset.UTC);
        var birth = birthDate.atStartOfDay();
        var years = today.getYear() - birth.getYear();
        if (birth.plusYears(years).isAfter(today)) {
            years--;
        }
        return years;
    }
}
