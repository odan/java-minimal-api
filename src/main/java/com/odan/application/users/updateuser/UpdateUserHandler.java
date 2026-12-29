package com.odan.application.users.updateuser;

import com.google.inject.Inject;
import com.odan.infrastructure.exception.InputValidationException;
import com.odan.infrastructure.exception.NotFoundException;
import com.odan.infrastructure.exception.ProblemDetail;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import io.javalin.openapi.HttpMethod;
import io.javalin.openapi.OpenApi;
import io.javalin.openapi.OpenApiContent;
import io.javalin.openapi.OpenApiParam;
import io.javalin.openapi.OpenApiRequestBody;
import io.javalin.openapi.OpenApiResponse;
import io.javalin.openapi.OpenApiSecurity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class UpdateUserHandler implements Handler
{

    private static final Logger logger = LoggerFactory.getLogger(UpdateUserHandler.class);

    private final UpdateUserValidator validator;

    private final UpdateUserRepository repository;

    @Inject
    public UpdateUserHandler(UpdateUserValidator validator, UpdateUserRepository repository)
    {
        this.validator = validator;
        this.repository = repository;
    }

    @OpenApi(path = "/api/users/{id}", methods = HttpMethod.PATCH, security = @OpenApiSecurity(name = "ApiKey"), pathParams = @OpenApiParam(name = "id", type = Long.class, required = true), requestBody = @OpenApiRequestBody(content = @OpenApiContent(from = UpdateUserRequest.class)), responses = {
            @OpenApiResponse(status = "204"),
            @OpenApiResponse(status = "400", content = @OpenApiContent(from = ProblemDetail.class)),
            @OpenApiResponse(status = "401"),
            @OpenApiResponse(status = "404", content = @OpenApiContent(from = ProblemDetail.class))
    })
    public void handle(Context ctx)
    {
        var id = ctx.pathParamAsClass("id", Long.class)
                .required()
                .get();

        var request = ctx.bodyAsClass(UpdateUserRequest.class);
        logger.info("Update user {}", id);

        var validationResult = validator.validate(id, request);

        if (!validationResult.isValid()) {
            throw new InputValidationException("Validation failed", validationResult);
        }

        try {
            if (!repository.existsUserId(id)) {
                throw new NotFoundException("User not found");
            }

            repository.updateUser(id, request);
            logger.info("User updated. User-ID: {}", id);
            ctx.status(204);
        } catch (RuntimeException exception) {
            logger.error("Failed to update user", exception);
            throw exception;
        }
    }
}
