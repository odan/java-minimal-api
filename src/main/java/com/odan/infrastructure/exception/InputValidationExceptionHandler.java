package com.odan.infrastructure.exception;

import io.javalin.http.Context;
import io.javalin.http.ExceptionHandler;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

public final class InputValidationExceptionHandler implements ExceptionHandler<InputValidationException>
{

    @Override
    public void handle(InputValidationException exception, Context context)
    {
        var errors = new LinkedHashMap<String, List<String>>();

        for (var error : exception.getValidationResult().getErrors()) {
            errors.computeIfAbsent(error.getField(), key -> new ArrayList<>())
                    .add(error.getMessage());
        }

        ValidationProblemDetails.respond(context, exception.getMessage(), errors);
    }

}
