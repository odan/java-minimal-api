package com.odan.application.users.updateuser;

import io.javalin.openapi.OpenApiByFields;
import java.time.LocalDate;
import org.openapitools.jackson.nullable.JsonNullable;

@OpenApiByFields
public final class UpdateUserRequest
{
    public JsonNullable<String> username = JsonNullable.undefined();
    public JsonNullable<String> email = JsonNullable.undefined();
    public JsonNullable<String> password = JsonNullable.undefined();
    public JsonNullable<String> firstName = JsonNullable.undefined();
    public JsonNullable<String> lastName = JsonNullable.undefined();
    public JsonNullable<LocalDate> dateOfBirth = JsonNullable.undefined();
    public JsonNullable<String> role = JsonNullable.undefined();
}
