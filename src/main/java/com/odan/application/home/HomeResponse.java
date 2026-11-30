package com.odan.application.home;

import io.javalin.openapi.OpenApiByFields;

@OpenApiByFields
public final class HomeResponse
{
    public String name;
    public String version;
    public String health;
    public String openapi;
}
