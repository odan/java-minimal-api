package com.odan.application.users.updateuser;

import com.google.inject.Inject;
import com.odan.infrastructure.validation.ValidationResult;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

public final class UpdateUserValidator
{

    private final Clock clock;

    @Inject
    public UpdateUserValidator(Clock clock)
    {
        this.clock = clock;
    }

    public ValidationResult validate(long id, UpdateUserRequest request)
    {
        var result = new ValidationResult();

        result.field("id", id).positive();

        result.field("firstName", request.firstName)
                .notBlank();

        result.field("lastName", request.lastName)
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
