package com.odan.infrastructure.logging;

import io.javalin.http.Context;
import io.javalin.http.RequestLogger;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class HttpRequestLogging implements RequestLogger
{

    private static final Logger logger = LoggerFactory.getLogger(HttpRequestLogging.class);

    private static final int MAX_REQUEST_BODY_BYTES = 65_536;

    private static final int MAX_RESPONSE_BODY_BYTES = 1024;

    private static final Set<String> SECRET_HEADERS = Set.of(
            "authorization",
            "proxy-authorization",
            "cookie",
            "set-cookie",
            "x-api-key");

    @Override
    public void handle(Context ctx, Float executionTimeMs)
    {
        logger.info(
                """
                        {} {} -> {} ({} ms)
                        request headers: {}
                        request body: {}
                        response headers: {}
                        response body: {}""",
                ctx.method(),
                ctx.path(),
                ctx.statusCode(),
                executionTimeMs,
                requestHeaders(ctx),
                body(ctx.body(), MAX_REQUEST_BODY_BYTES),
                responseHeaders(ctx),
                body(ctx.result(), MAX_RESPONSE_BODY_BYTES));
    }

    private static String requestHeaders(Context ctx)
    {
        var lines = new ArrayList<String>();
        ctx.headerMap().forEach((name, value) -> lines.add(name + ": " + headerValue(name, value)));

        return String.join("; ", lines);
    }

    private static String responseHeaders(Context ctx)
    {
        var response = ctx.res();
        var lines = new ArrayList<String>();
        for (var name : response.getHeaderNames()) {
            lines.add(name + ": " + headerValue(name, String.join(", ", response.getHeaders(name))));
        }

        return String.join("; ", lines);
    }

    private static String headerValue(String name, String value)
    {
        return SECRET_HEADERS.contains(name.toLowerCase(Locale.ROOT)) ? "[redacted]" : value;
    }

    private static String body(String value, int maxBytes)
    {
        if (value == null || value.isEmpty()) {
            return "";
        }

        var redacted = value.replaceAll("(?i)(\"password\"\\s*:\\s*\")[^\"]*(\")", "$1[redacted]$2");
        var bytes = redacted.getBytes(StandardCharsets.UTF_8);

        if (bytes.length <= maxBytes) {
            return redacted;
        }

        var end = maxBytes;
        while (end > 0 && (bytes[end] & 0b1100_0000) == 0b1000_0000) {
            end--;
        }

        return new String(bytes, 0, end, StandardCharsets.UTF_8) + "...";
    }
}
