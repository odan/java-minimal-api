package com.odan.application.users.findusers;

import com.google.inject.Inject;
import com.odan.application.users.findusers.FindUsersResponse.FindUsersItem;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import io.javalin.openapi.HttpMethod;
import io.javalin.openapi.OpenApi;
import io.javalin.openapi.OpenApiContent;
import io.javalin.openapi.OpenApiResponse;
import io.javalin.openapi.OpenApiSecurity;
import java.util.ArrayList;

public final class FindUsersHandler implements Handler
{

    private final FindUsersRepository repository;

    @Inject
    public FindUsersHandler(FindUsersRepository repository)
    {
        this.repository = repository;
    }

    @OpenApi(path = "/api/users", methods = HttpMethod.GET, security = @OpenApiSecurity(name = "ApiKey"), responses = {
            @OpenApiResponse(status = "200", content = @OpenApiContent(from = FindUsersResponse.class)),
            @OpenApiResponse(status = "401")
    })
    public void handle(Context ctx)
    {
        var query = new FindUsersQuery();
        query.firstName = ctx.queryParam("firstName");
        query.lastName = ctx.queryParam("lastName");
        query.email = ctx.queryParam("email");
        query.username = ctx.queryParam("username");

        var items = new ArrayList<FindUsersItem>();

        for (var row : repository.findUsers(query)) {
            var item = new FindUsersItem();
            item.id = row.id;
            item.username = row.username;
            item.email = row.email;
            item.firstName = row.firstName;
            item.lastName = row.lastName;
            items.add(item);
        }

        var response = new FindUsersResponse();
        response.users = items;
        ctx.json(response);
    }
}
