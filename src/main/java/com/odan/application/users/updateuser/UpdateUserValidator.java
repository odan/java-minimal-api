package com.odan.application.users.updateuser;

import com.google.inject.Inject;
import com.odan.application.util.validation.Emails;
import com.odan.application.util.validation.ValidationErrors;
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

    public void validate(int id, UpdateUserRequest request)
    {
        var errors = new ValidationErrors();
        if (request.username == null || request.username.isEmpty()) {
            errors.add("username", "Username is required.");
        } else if (request.username.length() < 3 || request.username.length() > 45) {
            errors.add("username", "Username must be between 3 and 45 characters.");
        }
        if (request.email != null && !Emails.isValid(request.email)) {
            errors.add("email", "E-Mail must be a valid email address.");
        }
        if (request.password != null) {
            if (request.password.isEmpty()) {
                errors.add("password", "Password is required.");
            } else if (request.password.length() < 8) {
                errors.add("password", "Password must be at least 8 characters long.");
            }
        }
        if (request.firstName != null && request.firstName.isEmpty()) {
            errors.add("firstName", "First name is required.");
        }
        if (request.lastName != null && request.lastName.isEmpty()) {
            errors.add("lastName", "Last name is required.");
        }
        if (request.role != null && request.role.isEmpty()) {
            errors.add("role", "Role is required.");
        }
        errors.throwIfAny();

        var username = request.username.strip();
        if (!username.isBlank() && repository.existsUsername(username, id)) {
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
}
