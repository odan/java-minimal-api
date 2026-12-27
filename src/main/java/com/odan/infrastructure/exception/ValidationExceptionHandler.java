package com.odan.infrastructure.exception;

import io.javalin.http.Context;
import io.javalin.http.ExceptionHandler;
import io.javalin.validation.ValidationException;
import java.util.LinkedHashMap;
import java.util.List;

public final class ValidationExceptionHandler implements ExceptionHandler<ValidationException>
{
    public void handle(ValidationException exception, Context context)
    {
        handle(exception, context, "Validation failed");
    }

    public void handle(ValidationException exception, Context context, String detail)
    {
        var errors = new LinkedHashMap<String, List<String>>();

        exception.getErrors().forEach(
                (field, fieldErrors) -> errors.put(
                        field,
                        fieldErrors.stream().map(error -> error.getMessage()).toList()));

        ValidationProblemDetails.respond(context, detail, errors);
    }
}
