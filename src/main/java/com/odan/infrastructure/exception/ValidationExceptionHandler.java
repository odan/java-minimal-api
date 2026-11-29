package com.odan.infrastructure.exception;

import com.odan.application.util.validation.InputValidationException;
import io.javalin.http.Context;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ValidationExceptionHandler
{

    private static final Logger logger = LoggerFactory.getLogger(ValidationExceptionHandler.class);

    public void handle(InputValidationException exception, Context ctx)
    {
        logger.warn("Validation failed for request {} {}", ctx.method(), ctx.path(), exception);
        ctx.status(400).json(
                new ValidationProblemDetails(
                        "https://tools.ietf.org/html/rfc7231#section-6.5.1",
                        exception.getMessage(),
                        400,
                        ctx.path(),
                        exception.errors()));
    }
}
