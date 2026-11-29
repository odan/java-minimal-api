package com.odan.application.users.updateuser;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.odan.application.users.createuser.FlexibleDateDeserializer;
import java.time.LocalDate;

public final class UpdateUserRequest
{

    public String username;

    public String email;

    public String password;

    public String firstName;

    public String lastName;

    @JsonDeserialize(using = FlexibleDateDeserializer.class)
    public LocalDate dateOfBirth;

    public String role;

    public String getUsername()
    {
        return username;
    }

    public String getEmail()
    {
        return email;
    }

    public String getPassword()
    {
        return password;
    }

    public String getFirstName()
    {
        return firstName;
    }

    public String getLastName()
    {
        return lastName;
    }

    public LocalDate getDateOfBirth()
    {
        return dateOfBirth;
    }

    public String getRole()
    {
        return role;
    }
}
