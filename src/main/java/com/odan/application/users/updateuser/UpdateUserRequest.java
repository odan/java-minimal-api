package com.odan.application.users.updateuser;

import io.javalin.openapi.OpenApiByFields;
import java.time.LocalDate;

@OpenApiByFields
public final class UpdateUserRequest
{
    public String username;
    public String email;
    public String password;
    public String firstName;
    public String lastName;
    public LocalDate dateOfBirth;
    public String role;
}
