package com.odan.application.users.findusers;

import com.google.inject.Inject;
import com.odan.application.users.findusers.FindUsersResponse.FindUsersItem;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import java.util.ArrayList;

public class FindUsersHandler implements Handler
{

    private final FindUsersRepository repository;

    @Inject
    public FindUsersHandler(FindUsersRepository repository)
    {
        this.repository = repository;
    }

    public void handle(Context ctx)
    {
        var items = new ArrayList<FindUsersItem>();
        for (var row : repository.findUsers()) {
            items.add(new FindUsersItem(row.id, row.username, row.email));
        }
        ctx.json(new FindUsersResponse(items));
    }
}
