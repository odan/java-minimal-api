package com.odan.infrastructure.exception;

import io.javalin.http.Context;
import io.javalin.http.ExceptionHandler;
import io.javalin.http.NotFoundResponse;

public final class NotFoundErrorHandler implements ExceptionHandler<NotFoundResponse>
{
    public void handle(NotFoundResponse exception, Context context)
    {
        context.status(404)
                .json(ProblemDetail.of(404, "Not Found", "The requested resource was not found"));
        context.contentType("application/problem+json");
    }
}
