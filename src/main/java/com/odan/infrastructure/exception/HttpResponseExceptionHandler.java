package com.odan.infrastructure.exception;

import io.javalin.http.Context;
import io.javalin.http.ExceptionHandler;
import io.javalin.http.HttpResponseException;

public final class HttpResponseExceptionHandler implements ExceptionHandler<HttpResponseException>
{
    public void handle(HttpResponseException exception, Context context)
    {
        context.status(exception.getStatus())
                .json(ProblemDetail.of(exception.getStatus(), exception.getMessage()));
        context.contentType("application/problem+json");
    }
}
