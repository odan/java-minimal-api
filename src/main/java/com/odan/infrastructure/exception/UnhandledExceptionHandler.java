package com.odan.infrastructure.exception;

import io.javalin.http.Context;
import io.javalin.http.ExceptionHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class UnhandledExceptionHandler implements ExceptionHandler<Exception>
{
    private static final Logger logger = LoggerFactory.getLogger(UnhandledExceptionHandler.class);

    public void handle(Exception exception, Context context)
    {
        logger.error("Unhandled exception on {} {}", context.method(), context.path(), exception);
        context.status(500)
                .json(ProblemDetail.of(500, "Internal Server Error", "An unexpected error occurred"));
        context.contentType("application/problem+json");
    }
}
