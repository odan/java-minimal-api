package com.odan.application.health;

import com.google.inject.Inject;
import com.odan.infrastructure.exception.ProblemDetail;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import io.javalin.openapi.HttpMethod;
import io.javalin.openapi.OpenApi;
import io.javalin.openapi.OpenApiContent;
import io.javalin.openapi.OpenApiResponse;

public final class HealthHandler implements Handler
{

    private final HealthRepository repository;

    @Inject
    public HealthHandler(HealthRepository repository)
    {
        this.repository = repository;
    }

    @OpenApi(path = "/health", methods = HttpMethod.GET, summary = "Health", operationId = "getHealth", tags = {
            "Health"}, responses = {
                    @OpenApiResponse(status = "200", content = {@OpenApiContent(from = HealthResponse.class)}),
                    @OpenApiResponse(status = "500", description = "Database unavailable", content = {
                            @OpenApiContent(from = ProblemDetail.class)})
            })
    public void handle(Context ctx)
    {
        repository.checkConnection();
        var response = new HealthResponse();
        response.status = "UP";
        ctx.json(response);
    }
}
