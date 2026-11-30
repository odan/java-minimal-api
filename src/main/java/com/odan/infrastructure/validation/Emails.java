package com.odan.infrastructure.validation;

public final class Emails
{

    private Emails()
    {
    }

    public static boolean isValid(String value)
    {
        return value != null && value.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    }
}
