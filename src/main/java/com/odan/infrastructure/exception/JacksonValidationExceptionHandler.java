package com.odan.infrastructure.exception;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import io.javalin.http.Context;
import io.javalin.http.ExceptionHandler;
import io.javalin.validation.ValidationError;
import io.javalin.validation.ValidationException;
import java.util.List;
import java.util.Map;

public final class JacksonValidationExceptionHandler
        implements
            ExceptionHandler<JsonProcessingException>
{
    private static final String BODY = "body";

    @Override
    public void handle(JsonProcessingException exception, Context context)
    {
        var errors = Map.<String, List<ValidationError<Object>>>of(
                fieldPath(exception),
                List.of(new ValidationError<>(errorMessage(exception))));

        new ValidationExceptionHandler()
                .handle(new ValidationException(errors), context);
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
