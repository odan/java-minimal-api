package com.odan.application.users.getuser;

import com.google.inject.Inject;
import io.javalin.http.Context;
import io.javalin.http.Handler;

public class GetUserHandler implements Handler
{

    private final GetUserRepository repository;

    @Inject
    public GetUserHandler(GetUserRepository repository)
    {
        this.repository = repository;
    }

    public void handle(Context ctx)
    {
        var id = userId(ctx);
        if (id == null) {
            return;
        }
        var user = repository.getUserById(id);
        ctx.json(new GetUserResponse(user.id, user.username));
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
