package com.odan.application.util.validation;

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
