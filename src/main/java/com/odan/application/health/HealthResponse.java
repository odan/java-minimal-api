package com.odan.application.health;

import io.javalin.openapi.OpenApiByFields;

@OpenApiByFields
public final class HealthResponse
{
    public String status;
}
