package com.odan.infrastructure.exception;

import io.javalin.http.Context;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ErrorExceptionHandler
{

    private static final Logger logger = LoggerFactory.getLogger(ErrorExceptionHandler.class);

    public void handle(Exception exception, Context ctx)
    {
        logger.error("Unhandled exception for request {} {}", ctx.method(), ctx.path(), exception);
        ctx.status(500);
        ctx.json(
                new ProblemDetails(
                        "rfc9110#section-15.6.1",
                        "Server error",
                        500,
                        "An unexpected error occurred",
                        ctx.path()));
        ctx.contentType("application/problem+json");
    }
}
