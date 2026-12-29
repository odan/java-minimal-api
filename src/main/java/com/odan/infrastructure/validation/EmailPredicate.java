package com.odan.infrastructure.validation;

import java.util.function.Predicate;
import java.util.regex.Pattern;

public final class EmailPredicate
{

    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private EmailPredicate()
    {
    }

    public static Predicate<String> isValid()
    {
        return value -> value != null && EMAIL.matcher(value).matches();
    }

}
