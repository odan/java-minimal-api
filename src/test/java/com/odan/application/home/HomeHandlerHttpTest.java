package com.odan.application.home;

import static io.restassured.RestAssured.get;
import static org.hamcrest.Matchers.equalTo;

import com.odan.testing.HttpTestExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(HttpTestExtension.class)
class HomeHandlerHttpTest
{

    @Test
    void shouldReturnService()
    {
        get("/")
                .then()
                .statusCode(200)
                .body("name", equalTo("Minimal API (Test)"))
                .body("version", equalTo("1.0.0"))
                .body("health", equalTo("/health"))
                .body("openapi", equalTo("/openapi"));
    }
}
