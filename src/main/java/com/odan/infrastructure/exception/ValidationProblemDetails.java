package com.odan.infrastructure.exception;

import io.javalin.http.Context;
import java.util.List;
import java.util.Map;

public final class ValidationProblemDetails
{

    private ValidationProblemDetails()
    {
    }

    public static void respond(Context context, String detail, Map<String, List<String>> errors)
    {
        var problemDetail = ProblemDetail.of(400, "Bad Request", detail);
        problemDetail.errors = errors;

        context.status(400).json(problemDetail);
        context.contentType("application/problem+json");
    }
}
