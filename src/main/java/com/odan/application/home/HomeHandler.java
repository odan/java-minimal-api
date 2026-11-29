package com.odan.application.home;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HomeHandler implements Handler
{

    private static final Logger logger = LoggerFactory.getLogger(HomeHandler.class);

    public void handle(Context ctx)
    {
        logger.info("Home action");
        ctx.contentType("application/json");
        ctx.result("\"Hello, World!\"");
    }
}
