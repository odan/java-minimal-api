package com.odan.application.users.createuser;

import com.google.inject.Inject;
import com.odan.application.util.validation.Emails;
import com.odan.application.util.validation.ValidationErrors;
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

    public void validate(CreateUserRequest request)
    {
        var errors = new ValidationErrors();
        if (missing(request.username)) {
            errors.add("username", "Username is required.");
        }
        if (request.username != null && (request.username.length() < 3 || request.username.length() > 45)) {
            errors.add("username", "Username must be between 3 and 45 characters.");
        }
        if (missing(request.email)) {
            errors.add("email", "E-Mail is required.");
        }
        if (request.email != null && !Emails.isValid(request.email)) {
            errors.add("email", "E-Mail must be a valid email address.");
        }
        if (missing(request.password)) {
            errors.add("password", "Password is required.");
        }
        if (request.password != null && request.password.length() < 8) {
            errors.add("password", "Password must be at least 8 characters long.");
        }
        if (missing(request.firstName)) {
            errors.add("firstName", "First name is required.");
        }
        if (missing(request.lastName)) {
            errors.add("lastName", "Last name is required.");
        }
        if (missing(request.role)) {
            errors.add("role", "Role is required.");
        }
        errors.throwIfAny();

        var username = request.username == null ? "" : request.username.strip();
        if (!username.isBlank() && repository.existsUsername(username)) {
            errors.add("username", "Username already taken");
        }
        if (request.dateOfBirth != null && age(request.dateOfBirth) < 18) {
            errors.add("dateOfBirth", "Must be over 18 years old");
        }
        errors.throwIfAny();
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

    private static boolean missing(String value)
    {
        return value == null || value.isEmpty();
    }
}
