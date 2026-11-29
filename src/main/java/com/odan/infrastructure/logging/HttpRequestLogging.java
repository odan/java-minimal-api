package com.odan.infrastructure.logging;

import io.javalin.http.Context;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class HttpRequestLogging
{

    private static final Logger logger = LoggerFactory.getLogger(HttpRequestLogging.class);

    public void after(Context ctx)
    {
        logger.info("{} {} -> {}", ctx.method(), ctx.path(), ctx.statusCode());
    }
}
