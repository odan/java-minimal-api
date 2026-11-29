package com.odan.application.util.validation;

import io.javalin.validation.ValidationError;
import io.javalin.validation.ValidationException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ValidationErrors
{

    private final Map<String, List<ValidationError<Object>>> errors = new LinkedHashMap<>();

    public void add(String field, String message)
    {
        var messages = errors.computeIfAbsent(field, key -> new ArrayList<>());
        if (messages.stream().noneMatch(error -> message.equals(error.getMessage()))) {
            messages.add(new ValidationError<>(message));
        }
    }

    public void throwIfAny()
    {
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }
}
