package com.odan.infrastructure.exception;

import io.javalin.http.Context;

public final class NotFoundExceptionHandler
{

    public static final String DETAIL = "notFoundDetail";

    public void handle(Context ctx)
    {
        String detail = ctx.attribute(DETAIL);
        if (detail == null || detail.isBlank()) {
            detail = "Not found";
        }
        ctx.status(404).json(
                new ProblemDetails(
                        "rfc9110#section-15.5.5",
                        "Not found",
                        404,
                        detail,
                        ctx.path()));
        ctx.contentType("application/problem+json");
    }
}
