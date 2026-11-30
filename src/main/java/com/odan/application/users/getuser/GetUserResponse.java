package com.odan.application.users.getuser;

import io.javalin.openapi.OpenApiByFields;

@OpenApiByFields
public final class GetUserResponse
{
    public long userId;
    public String userName;
}
