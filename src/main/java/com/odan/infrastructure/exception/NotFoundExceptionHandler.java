package com.odan.infrastructure.exception;

import io.javalin.http.Context;
import io.javalin.http.ExceptionHandler;

public final class NotFoundExceptionHandler implements ExceptionHandler<NotFoundException>
{
    public void handle(NotFoundException exception, Context ctx)
    {
        ctx.status(404).json(ProblemDetail.of(404, exception.getMessage()));
        ctx.contentType("application/problem+json");
    }
}
