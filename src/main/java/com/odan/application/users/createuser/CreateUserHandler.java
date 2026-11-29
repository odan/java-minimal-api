package com.odan.application.users.createuser;

import com.google.inject.Inject;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CreateUserHandler implements Handler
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

    public void handle(Context ctx)
    {
        var request = ctx.bodyAsClass(CreateUserRequest.class);
        logger.info("Create new user");
        validator.validate(request);
        try {
            var userId = repository.insertUser(request.username == null ? "" : request.username);
            logger.info("User created. User-ID: {}", userId);
            ctx.header("Location", "/api/users/" + userId);
            ctx.status(201).json(new CreateUserResponse(userId));
        } catch (RuntimeException exception) {
            logger.error("Failed to create user", exception);
            throw exception;
        }
    }
}
