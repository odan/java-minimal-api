package com.odan.application.home;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import io.javalin.openapi.HttpMethod;
import io.javalin.openapi.OpenApi;
import io.javalin.openapi.OpenApiContent;
import io.javalin.openapi.OpenApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HomeHandler implements Handler
{

    private static final Logger logger = LoggerFactory.getLogger(HomeHandler.class);

    @OpenApi(path = "/", methods = HttpMethod.GET, summary = "Hello", operationId = "getHome", tags = {
            "Home"}, responses = {
                    @OpenApiResponse(status = "200", description = "JSON string", content = {
                            @OpenApiContent(from = String.class)
                    })
            })
    public void handle(Context ctx)
    {
        logger.info("Home action");
        ctx.contentType("application/json");
        ctx.result("\"Hello, World!\"");
    }
}
