package com.odan.infrastructure.exception;

import io.javalin.http.Context;
import io.javalin.http.ExceptionHandler;
import io.javalin.validation.ValidationException;
import java.util.LinkedHashMap;
import java.util.stream.Collectors;

public final class ValidationExceptionHandler implements ExceptionHandler<ValidationException>
{
    public void handle(ValidationException exception, Context context)
    {
        var errors = exception.getErrors().entrySet().stream()
                .collect(
                        Collectors.toMap(
                                entry -> entry.getKey(),
                                entry -> entry.getValue().stream()
                                        .map(error -> error.getMessage())
                                        .toList(),
                                (left, right) -> left,
                                LinkedHashMap::new));

        var problemDetail = ProblemDetail.of(400, "Bad Request", "Validation failed");
        problemDetail.errors = errors;

        context.status(400).json(problemDetail);
        context.contentType("application/problem+json");
    }
}
