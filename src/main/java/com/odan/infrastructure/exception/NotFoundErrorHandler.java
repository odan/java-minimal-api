package com.odan.infrastructure.exception;

import io.javalin.http.Context;
import io.javalin.http.Handler;

public final class NotFoundErrorHandler implements Handler
{
    public void handle(Context context)
    {
        if (context.result() != null) {
            return;
        }

        context.json(ProblemDetail.of(404, "Not Found", "The requested resource was not found"));
        context.contentType("application/problem+json");
    }
}
