package com.odan.application.users.deleteuser;

import com.google.inject.Inject;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import io.javalin.openapi.HttpMethod;
import io.javalin.openapi.OpenApi;
import io.javalin.openapi.OpenApiParam;
import io.javalin.openapi.OpenApiResponse;
import io.javalin.openapi.OpenApiSecurity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DeleteUserHandler implements Handler
{

    private static final Logger logger = LoggerFactory.getLogger(DeleteUserHandler.class);

    private final DeleteUserRepository repository;

    @Inject
    public DeleteUserHandler(DeleteUserRepository repository)
    {
        this.repository = repository;
    }

    @OpenApi(path = "/api/users/{id}", methods = HttpMethod.DELETE, summary = "Delete user", operationId = "deleteUser", tags = {
            "Users"}, security = {@OpenApiSecurity(name = "ApiKey")}, pathParams = {
                    @OpenApiParam(name = "id", type = Integer.class, description = "User id", required = true)}, responses = {
                            @OpenApiResponse(status = "204", description = "Deleted"),
                            @OpenApiResponse(status = "401", description = "Missing or invalid API key"),
                            @OpenApiResponse(status = "404", description = "Missing user or non-integer id")
                    })
    public void handle(Context ctx)
    {
        var id = userId(ctx);
        if (id == null) {
            return;
        }
        logger.info("Delete user {}", id);
        try {
            if (repository.deleteUser(id) == 0) {
                ctx.status(404);
                return;
            }
            logger.info("User deleted. User-ID: {}", id);
            ctx.status(204);
        } catch (RuntimeException exception) {
            logger.error("Failed to delete user", exception);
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
