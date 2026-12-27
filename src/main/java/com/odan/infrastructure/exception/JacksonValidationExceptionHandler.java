package com.odan.infrastructure.exception;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import io.javalin.http.Context;
import io.javalin.http.ExceptionHandler;
import java.util.LinkedHashMap;
import java.util.List;

public final class JacksonValidationExceptionHandler
        implements
            ExceptionHandler<JsonProcessingException>
{
    private static final String BODY = "body";

    @Override
    public void handle(JsonProcessingException exception, Context context)
    {
        var errors = new LinkedHashMap<String, List<String>>();
        errors.put(fieldPath(exception), List.of(errorMessage(exception)));

        ValidationProblemDetails.respond(context, "Validation failed", errors);
    }

    private static String fieldPath(JsonProcessingException exception)
    {
        if (!(exception instanceof JsonMappingException mappingException)) {
            return BODY;
        }

        var path = new StringBuilder();

        for (var reference : mappingException.getPath()) {
            var fieldName = reference.getFieldName();

            if (fieldName != null) {
                if (!path.isEmpty()) {
                    path.append('.');
                }

                path.append(fieldName);
            } else if (reference.getIndex() >= 0) {
                path.append('[')
                        .append(reference.getIndex())
                        .append(']');
            }
        }

        return path.isEmpty() ? BODY : path.toString();
    }

    private static String errorMessage(JsonProcessingException exception)
    {
        return exception instanceof JsonMappingException
                ? "Invalid value"
                : "Invalid JSON";
    }
}
