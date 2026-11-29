package com.odan.application.users.getuser;

import com.google.inject.Inject;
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
                            @OpenApiResponse(status = "200", content = {
                                    @OpenApiContent(from = GetUserResponse.class)}),
                            @OpenApiResponse(status = "400", description = "Non-integer id", content = {
                                    @OpenApiContent(from = ValidationProblemDetails.class)}),
                            @OpenApiResponse(status = "401", description = "Missing or invalid API key"),
                            @OpenApiResponse(status = "500", description = "User not found", content = {
                                    @OpenApiContent(from = ProblemDetails.class)})
                    })
    public void handle(Context ctx)
    {
        int id = ctx.pathParamAsClass("id", Integer.class)
                .required()
                .get();

        var user = repository.getUserById(id);

        ctx.json(new GetUserResponse(user.id, user.username));
    }
}
