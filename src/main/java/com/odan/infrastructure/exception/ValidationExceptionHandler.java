package com.odan.infrastructure.exception;

import io.javalin.http.Context;
import io.javalin.validation.ValidationError;
import io.javalin.validation.ValidationException;
import java.util.LinkedHashMap;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ValidationExceptionHandler
{

    private static final Logger logger = LoggerFactory.getLogger(ValidationExceptionHandler.class);

    public void handle(ValidationException exception, Context ctx)
    {
        logger.warn("Validation failed for request {} {}", ctx.method(), ctx.path(), exception);
        var errors = new LinkedHashMap<String, List<String>>();
        exception.getErrors().forEach((field, fieldErrors) -> errors.put(field, messages(fieldErrors)));
        ctx.status(400).json(
                new ValidationProblemDetails(
                        "https://tools.ietf.org/html/rfc7231#section-6.5.1",
                        "One or more validation errors occurred.",
                        400,
                        ctx.path(),
                        errors));
    }

    private static List<String> messages(List<ValidationError<Object>> fieldErrors)
    {
        return fieldErrors.stream().map(ValidationError::getMessage).distinct().toList();
    }
}
