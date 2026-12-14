package com.odan.infrastructure.security;

import com.google.inject.Inject;
import com.odan.config.AppConfig;
import io.javalin.http.Context;
import io.javalin.http.UnauthorizedResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public final class ApiKeyAuthenticator
{

    private final byte[] expectedKey;

    @Inject
    public ApiKeyAuthenticator(AppConfig config)
    {
        expectedKey = config.apiKey().orElse("").getBytes(StandardCharsets.UTF_8);
    }

    public void authenticate(Context ctx)
    {
        var supplied = ctx.header("X-API-Key");

        var isValid = expectedKey.length > 0 && supplied != null
                && MessageDigest.isEqual(expectedKey, supplied.getBytes(StandardCharsets.UTF_8));

        if (!isValid) {
            ctx.header("WWW-Authenticate", "ApiKey");
            throw new UnauthorizedResponse("Missing or invalid API key");
        }
    }
}
