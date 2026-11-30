package com.odan.infrastructure.security;

import com.google.inject.Inject;
import com.odan.config.AppConfig;
import io.javalin.http.Context;
import io.javalin.http.UnauthorizedResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;

public final class ApiKeyAuthenticator
{

    private final AppConfig config;

    @Inject
    public ApiKeyAuthenticator(AppConfig config)
    {
        this.config = config;
    }

    public void authenticate(Context ctx)
    {
        var expectedKeys = expectedKeys();
        var supplied = ctx.header("X-API-Key");
        if (expectedKeys.isEmpty() || supplied == null || !matches(supplied, expectedKeys)) {
            ctx.header("WWW-Authenticate", "ApiKey");
            throw new UnauthorizedResponse("Missing or invalid API key");
        }
    }

    private List<String> expectedKeys()
    {
        var fromList = split(config.apiKeys().orElse(""));
        if (!fromList.isEmpty()) {
            return fromList;
        }
        var single = config.apiKey().orElse("");
        if (single == null || single.isBlank()) {
            return List.of();
        }
        return List.of(single);
    }

    private static List<String> split(String raw)
    {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        var keys = new ArrayList<String>();
        for (var part : raw.split("[;,]")) {
            var key = part.trim();
            if (!key.isEmpty()) {
                keys.add(key);
            }
        }
        return keys;
    }

    private static boolean matches(String supplied, List<String> expectedKeys)
    {
        var suppliedBytes = supplied.getBytes(StandardCharsets.UTF_8);
        for (var expected : expectedKeys) {
            var expectedBytes = expected.getBytes(StandardCharsets.UTF_8);
            if (expectedBytes.length == suppliedBytes.length && MessageDigest.isEqual(expectedBytes, suppliedBytes)) {
                return true;
            }
        }
        return false;
    }
}
