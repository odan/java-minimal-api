package com.odan.application.users.deleteuser;

import com.google.inject.Inject;
import com.odan.infrastructure.exception.NotFoundException;
import com.odan.infrastructure.exception.ProblemDetails;
import com.odan.infrastructure.exception.ValidationProblemDetails;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import io.javalin.openapi.HttpMethod;
import io.javalin.openapi.OpenApi;
import io.javalin.openapi.OpenApiContent;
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
                            @OpenApiResponse(status = "400", description = "Non-integer id", content = {
                                    @OpenApiContent(from = ValidationProblemDetails.class)}),
                            @OpenApiResponse(status = "401", description = "Missing or invalid API key"),
                            @OpenApiResponse(status = "404", description = "Missing user", content = {
                                    @OpenApiContent(from = ProblemDetails.class)})
                    })
    public void handle(Context ctx)
    {
        int id = ctx.pathParamAsClass("id", Integer.class)
                .required()
                .get();

        logger.info("Delete user {}", id);

        try {
            repository.deleteUser(id);
            logger.info("User deleted. User-ID: {}", id);

            ctx.status(204);
        } catch (NotFoundException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            logger.error("Failed to delete user", exception);
            throw exception;
        }
    }
}
