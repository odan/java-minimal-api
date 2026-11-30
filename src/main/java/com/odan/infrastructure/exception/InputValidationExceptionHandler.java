package com.odan.infrastructure.exception;

import io.javalin.http.Context;
import io.javalin.http.ExceptionHandler;
import io.javalin.validation.ValidationError;
import io.javalin.validation.ValidationException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

public final class InputValidationExceptionHandler implements ExceptionHandler<InputValidationException>
{

    @Override
    public void handle(InputValidationException exception, Context context)
    {
        var errors = new LinkedHashMap<String, List<ValidationError<Object>>>();

        for (var error : exception.getValidationResult().getErrors()) {
            errors.computeIfAbsent(error.getField(), key -> new ArrayList<>())
                    .add(new ValidationError<>(error.getMessage()));
        }

        new ValidationExceptionHandler().handle(new ValidationException(errors), context);
    }

}
