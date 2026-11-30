package com.odan.infrastructure.exception;

import io.javalin.http.Context;
import io.javalin.http.Handler;

public final class InternalServerErrorHandler implements Handler
{
    public void handle(Context context)
    {
        if (context.result() != null) {
            return;
        }

        context.json(ProblemDetail.of(500, "Internal Server Error", "An unexpected error occurred"));
        context.contentType("application/problem+json");
    }
}
