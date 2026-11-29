package com.odan.application.users.updateuser;

import com.google.inject.Inject;
import com.odan.infrastructure.exception.ValidationProblemDetails;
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

public class UpdateUserHandler implements Handler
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

    @OpenApi(path = "/api/users/{id}", methods = HttpMethod.PUT, summary = "Update user", description = "Returns 204 even when no row matches.", operationId = "updateUser", tags = {
            "Users"}, security = {@OpenApiSecurity(name = "ApiKey")}, pathParams = {
                    @OpenApiParam(name = "id", type = Integer.class, description = "User id", required = true)}, requestBody = @OpenApiRequestBody(content = {
                            @OpenApiContent(from = UpdateUserRequest.class)}), responses = {
                                    @OpenApiResponse(status = "204", description = "Updated or missing user"),
                                    @OpenApiResponse(status = "400", content = {
                                            @OpenApiContent(from = ValidationProblemDetails.class)}),
                                    @OpenApiResponse(status = "401", description = "Missing or invalid API key"),
                                    @OpenApiResponse(status = "404", description = "Non-integer id")
                            })
    public void handle(Context ctx)
    {
        var id = userId(ctx);
        if (id == null) {
            return;
        }
        var request = ctx.bodyAsClass(UpdateUserRequest.class);
        logger.info("Update user {}", id);
        validator.validate(id, request);
        try {
            repository.updateUser(id, request.username == null ? "" : request.username, request.email);
            logger.info("User updated. User-ID: {}", id);
            ctx.status(204);
        } catch (RuntimeException exception) {
            logger.error("Failed to update user", exception);
            throw exception;
        }
    }

    private static Integer userId(Context ctx)
    {
        try {
            return Integer.valueOf(ctx.pathParam("id"));
        } catch (NumberFormatException exception) {
            ctx.status(404);
            return null;
        }
    }
}
