package com.odan.infrastructure.validation;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

public final class DatePredicate
{

    private DatePredicate()
    {
    }

    public static int age(LocalDate birthDate, Clock clock)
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
