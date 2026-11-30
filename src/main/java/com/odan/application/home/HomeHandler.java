package com.odan.application.home;

import com.google.inject.Inject;
import com.odan.config.AppConfig;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import io.javalin.openapi.HttpMethod;
import io.javalin.openapi.OpenApi;
import io.javalin.openapi.OpenApiContent;
import io.javalin.openapi.OpenApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class HomeHandler implements Handler
{

    private static final Logger logger = LoggerFactory.getLogger(HomeHandler.class);

    private final AppConfig config;

    @Inject
    public HomeHandler(AppConfig config)
    {
        this.config = config;
    }

    @OpenApi(path = "/", methods = HttpMethod.GET, summary = "Service", operationId = "getHome", tags = {
            "Home"}, responses = {
                    @OpenApiResponse(status = "200", content = {@OpenApiContent(from = HomeResponse.class)})
            })
    public void handle(Context ctx)
    {
        logger.info("Home action");
        var response = new HomeResponse();
        response.name = config.appName();
        response.version = config.appVersion();
        response.health = "/health";
        response.openapi = "/openapi";
        ctx.json(response);
    }
}
