package com.odan.infrastructure.validation;

import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;

public final class DatePredicate
{

    private DatePredicate()
    {
    }

    public static int age(LocalDate birthDate, Clock clock)
    {
        var today = LocalDate.ofInstant(clock.instant(), clock.getZone());

        return Period.between(birthDate, today).getYears();
    }

}
