package com.odan.infrastructure.exception;

import com.fasterxml.jackson.core.JacksonException;
import io.javalin.http.Context;
import io.javalin.http.ExceptionHandler;

public final class JacksonExceptionHandler implements ExceptionHandler<JacksonException>
{
    public void handle(JacksonException exception, Context context)
    {
        context.status(400)
                .json(ProblemDetail.of(400, "Bad Request", "Invalid JSON"))
                .contentType("application/problem+json");
    }
}
