package com.odan.application.users.findusers;

import io.javalin.openapi.OpenApiByFields;
import java.util.List;

@OpenApiByFields
public final class FindUsersResponse
{
    public List<FindUsersItem> users;

    @OpenApiByFields
    public static final class FindUsersItem
    {
        public long id;
        public String username;
        public String email;
        public String firstName;
        public String lastName;
    }
}
