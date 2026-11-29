package com.odan.application.users.getuser;

import com.google.inject.Inject;
import com.odan.infrastructure.exception.ProblemDetails;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import io.javalin.openapi.HttpMethod;
import io.javalin.openapi.OpenApi;
import io.javalin.openapi.OpenApiContent;
import io.javalin.openapi.OpenApiParam;
import io.javalin.openapi.OpenApiResponse;
import io.javalin.openapi.OpenApiSecurity;

public class GetUserHandler implements Handler
{

    private final GetUserRepository repository;

    @Inject
    public GetUserHandler(GetUserRepository repository)
    {
        this.repository = repository;
    }

    @OpenApi(path = "/api/users/{id}", methods = HttpMethod.GET, summary = "Get user", operationId = "getUser", tags = {
            "Users"}, security = {@OpenApiSecurity(name = "ApiKey")}, pathParams = {
                    @OpenApiParam(name = "id", type = Integer.class, description = "User id", required = true)}, responses = {
                            @OpenApiResponse(status = "200", content = {@OpenApiContent(from = GetUserResponse.class)}),
                            @OpenApiResponse(status = "401", description = "Missing or invalid API key"),
                            @OpenApiResponse(status = "404", description = "Non-integer id"),
                            @OpenApiResponse(status = "500", description = "User not found", content = {
                                    @OpenApiContent(from = ProblemDetails.class)})
                    })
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
