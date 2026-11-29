package com.odan.application.util.validation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ValidationErrors
{

    private final Map<String, List<String>> errors = new LinkedHashMap<>();

    public void add(String field, String message)
    {
        var messages = errors.computeIfAbsent(field, key -> new ArrayList<>());
        if (!messages.contains(message)) {
            messages.add(message);
        }
    }

    public void throwIfAny()
    {
        if (!errors.isEmpty()) {
            throw new InputValidationException(errors);
        }
    }
}
