package com.odan.infrastructure.validation;

import java.util.function.Predicate;

public final class EmailPredicate
{

    private EmailPredicate()
    {
    }

    public static Predicate<String> isValid()
    {
        return value -> value != null && value.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    }

}
