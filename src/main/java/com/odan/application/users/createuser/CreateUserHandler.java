package com.odan.application.users.createuser;

import com.google.inject.Inject;
import com.odan.infrastructure.exception.ProblemDetail;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import io.javalin.openapi.HttpMethod;
import io.javalin.openapi.OpenApi;
import io.javalin.openapi.OpenApiContent;
import io.javalin.openapi.OpenApiRequestBody;
import io.javalin.openapi.OpenApiResponse;
import io.javalin.openapi.OpenApiSecurity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class CreateUserHandler implements Handler
{

    private static final Logger logger = LoggerFactory.getLogger(CreateUserHandler.class);

    private final CreateUserValidator validator;

    private final CreateUserRepository repository;

    @Inject
    public CreateUserHandler(CreateUserValidator validator, CreateUserRepository repository)
    {
        this.validator = validator;
        this.repository = repository;
    }

    @OpenApi(path = "/api/users", methods = HttpMethod.POST, summary = "Create user", operationId = "createUser", tags = {
            "Users"}, security = {@OpenApiSecurity(name = "ApiKey")}, requestBody = @OpenApiRequestBody(content = {
                    @OpenApiContent(from = CreateUserRequest.class)}), responses = {
                            @OpenApiResponse(status = "201", description = "Created", content = {
                                    @OpenApiContent(from = CreateUserResponse.class)
                            }),
                            @OpenApiResponse(status = "400", content = {
                                    @OpenApiContent(from = ProblemDetail.class)}),
                            @OpenApiResponse(status = "401", description = "Missing or invalid API key")
                    })
    public void handle(Context ctx)
    {
        var request = ctx.bodyAsClass(CreateUserRequest.class);
        logger.info("Create new user");

        validator.validate(request).throwIfInvalid();

        try {
            var userId = repository.insertUser(request);
            logger.info("User created. User-ID: {}", userId);

            ctx.header("Location", "/api/users/" + userId);
            var response = new CreateUserResponse();
            response.userId = userId;
            ctx.status(201).json(response);
        } catch (RuntimeException exception) {
            logger.error("Failed to create user", exception);
            throw exception;
        }
    }
}
