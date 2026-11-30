package com.odan.application.users.createuser;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import io.javalin.openapi.OpenApiByFields;
import java.time.LocalDate;

@OpenApiByFields
public final class CreateUserRequest
{

    public String username;

    public String email;

    public String password;

    public String firstName;

    public String lastName;

    @JsonDeserialize(using = FlexibleDateDeserializer.class)
    public LocalDate dateOfBirth;

    public String role = "User";

}
