package com.odan.application.users.findusers;

import com.google.inject.Inject;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import io.javalin.openapi.HttpMethod;
import io.javalin.openapi.OpenApi;
import io.javalin.openapi.OpenApiContent;
import io.javalin.openapi.OpenApiResponse;
import io.javalin.openapi.OpenApiSecurity;

public final class FindUsersHandler implements Handler
{

    private final FindUsersRepository repository;

    private final FindUsersMapper mapper;

    @Inject
    public FindUsersHandler(FindUsersRepository repository, FindUsersMapper mapper)
    {
        this.repository = repository;
        this.mapper = mapper;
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

        ctx.json(mapper.toResponse(repository.findUsers(query)));
    }
}
