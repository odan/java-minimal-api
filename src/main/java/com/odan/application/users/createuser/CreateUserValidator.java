package com.odan.application.users.createuser;

import com.google.inject.Inject;
import com.odan.application.util.validation.Emails;
import com.odan.infrastructure.validation.ValidationResult;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

public final class CreateUserValidator
{

    private final CreateUserRepository repository;

    private final Clock clock;

    @Inject
    public CreateUserValidator(CreateUserRepository repository, Clock clock)
    {
        this.repository = repository;
        this.clock = clock;
    }

    public ValidationResult validate(CreateUserRequest request)
    {
        var result = new ValidationResult();

        result.field("username", request.username)
                .notNull()
                .notBlank()
                .check(
                        username -> username.length() < 3 || username.length() > 45,
                        "Username must be between 3 and 45 characters.")
                .check(username -> repository.existsUsername(username.strip()), "Username already taken");

        result.field("email", request.email)
                .notNull()
                .notBlank()
                .check(email -> !Emails.isValid(email), "E-Mail must be a valid email address.");

        result.field("password", request.password)
                .notNull()
                .notBlank()
                .check(password -> password.length() < 8, "Password must be at least 8 characters long.");

        result.field("firstName", request.firstName)
                .notNull()
                .notBlank();

        result.field("lastName", request.lastName)
                .notNull()
                .notBlank();

        result.field("role", request.role)
                .notNull("Role is required.")
                .notBlank("Role is required.");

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
