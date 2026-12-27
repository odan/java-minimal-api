package com.odan.application.users.createuser;

import com.google.inject.Inject;
import com.odan.infrastructure.exception.InputValidationException;
import com.odan.infrastructure.exception.ProblemDetail;
import com.odan.infrastructure.security.PasswordHasher;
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

    private final PasswordHasher passwordHasher;

    @Inject
    public CreateUserHandler(
            CreateUserValidator validator,
            CreateUserRepository repository,
            PasswordHasher passwordHasher)
    {
        this.validator = validator;
        this.repository = repository;
        this.passwordHasher = passwordHasher;
    }

    @OpenApi(path = "/api/users", methods = HttpMethod.POST, security = @OpenApiSecurity(name = "ApiKey"), requestBody = @OpenApiRequestBody(content = @OpenApiContent(from = CreateUserRequest.class)), responses = {
            @OpenApiResponse(status = "201", content = @OpenApiContent(from = CreateUserResponse.class)),
            @OpenApiResponse(status = "400", content = @OpenApiContent(from = ProblemDetail.class)),
            @OpenApiResponse(status = "401")
    })
    public void handle(Context ctx)
    {
        var request = ctx.bodyAsClass(CreateUserRequest.class);
        logger.info("Create new user");

        var validationResult = validator.validate(request);

        if (!validationResult.isValid()) {
            throw new InputValidationException("Validation failed", validationResult);
        }

        try {
            var user = new CreateUser();
            user.username = request.username;
            user.email = request.email;
            user.passwordHash = passwordHasher.hash(request.password);
            user.firstName = request.firstName;
            user.lastName = request.lastName;
            user.dateOfBirth = request.dateOfBirth;
            user.role = request.role;

            var userId = repository.insertUser(user);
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
