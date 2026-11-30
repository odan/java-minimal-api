package com.odan.infrastructure.validation;

import io.javalin.validation.ValidationError;
import io.javalin.validation.ValidationException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ValidationResult
{
    private final Map<String, List<ValidationError<Object>>> errors = new LinkedHashMap<>();

    void add(String field, String message)
    {
        if (message != null) {
            errors.computeIfAbsent(field, key -> new ArrayList<>())
                    .add(new ValidationError<>(message));
        }
    }

    public <T> FieldValidation<T> field(String name, T value)
    {
        return new FieldValidation<>(this, name, value);
    }

    public <E> FieldValidation<Collection<E>> collection(String name, Collection<E> values)
    {
        return field(name, values);
    }

    public boolean isValid()
    {
        return errors.isEmpty();
    }

    public void throwIfInvalid()
    {
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }
}
