package com.odan.infrastructure.logging;

import io.javalin.http.Context;
import io.javalin.http.RequestLogger;
import java.util.ArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class HttpRequestLogging implements RequestLogger
{

    private static final Logger logger = LoggerFactory.getLogger(HttpRequestLogging.class);

    private static final int MAX_REQUEST_BODY_LENGTH = 1024;

    private static final int MAX_RESPONSE_BODY_LENGTH = 1024;

    @Override
    public void handle(Context ctx, Float executionTimeMs)
    {
        logger.info("{} {} -> {} ({} ms)", ctx.method(), ctx.path(), ctx.statusCode(), executionTimeMs);

        // Level is set on com.odan.infrastructure.logging.HttpRequestLogging in logback.xml.
        if (logger.isDebugEnabled()) {
            logger.debug(
                    """
                            request headers: {}
                            response headers: {}
                            request body: {}
                            response body: {}""",
                    requestHeaders(ctx),
                    responseHeaders(ctx),
                    body(ctx.body(), MAX_REQUEST_BODY_LENGTH),
                    body(ctx.result(), MAX_RESPONSE_BODY_LENGTH));
        }
    }

    private static String requestHeaders(Context ctx)
    {
        var lines = new ArrayList<String>();
        ctx.headerMap().forEach((name, value) -> lines.add(name + ": " + value));

        return String.join("; ", lines);
    }

    private static String responseHeaders(Context ctx)
    {
        var response = ctx.res();
        var lines = new ArrayList<String>();
        for (var name : response.getHeaderNames()) {
            lines.add(name + ": " + String.join(", ", response.getHeaders(name)));
        }

        return String.join("; ", lines);
    }

    private static String body(String value, int maxLength)
    {
        if (value == null || value.isEmpty()) {
            return "";
        }

        if (value.length() <= maxLength) {
            return value;
        }

        return value.substring(0, maxLength) + "...";
    }
}
