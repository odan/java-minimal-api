package com.odan.application.users.updateuser;

import com.google.inject.Inject;
import io.javalin.http.Context;
import io.javalin.http.Handler;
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
