package com.odan.testing;

import static io.restassured.RestAssured.given;

import io.restassured.specification.RequestSpecification;

public final class ApiClient
{

    private ApiClient()
    {
    }

    public static RequestSpecification api()
    {
        return given().header("X-API-Key", HttpTestExtension.API_KEY);
    }
}
