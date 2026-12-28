package com.odan.application.users.findusers;

import static io.restassured.RestAssured.get;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;

import com.odan.testing.ApiClient;
import com.odan.testing.HttpTestExtension;
import com.odan.testing.TestClock;
import com.odan.testing.TestDatabase;
import io.restassured.http.ContentType;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(HttpTestExtension.class)
class FindUsersHttpTest
{

    @BeforeEach
    void setUp()
    {
        TestDatabase.clearUsers();
        TestClock.set("2023-12-31T00:00:00Z");
    }

    @Test
    void shouldReturnEmptyList()
    {
        ApiClient.api()
                .when()
                .get("/api/users")
                .then()
                .statusCode(200)
                .body("users", hasSize(0));
    }

    @Test
    void shouldReturnCreatedUsersWithoutEmail()
    {
        create("john", "john@example.com", "John");
        create("sally", "sally@example.com", "Sally");

        ApiClient.api()
                .when()
                .get("/api/users")
                .then()
                .statusCode(200)
                .body("users", hasSize(2))
                .body("users[0].id", equalTo(1))
                .body("users[0].username", equalTo("john"))
                .body("users[0].email", equalTo("john@example.com"))
                .body("users[1].id", equalTo(2))
                .body("users[1].username", equalTo("sally"))
                .body("users[1].email", equalTo("sally@example.com"));
    }

    @Test
    void shouldRequireApiKey()
    {
        get("/api/users")
                .then()
                .statusCode(401)
                .contentType("application/problem+json")
                .header("WWW-Authenticate", "ApiKey")
                .body("type", equalTo("about:blank"))
                .body("title", equalTo("Unauthorized"))
                .body("status", equalTo(401))
                .body("detail", equalTo("Missing or invalid API key"));
    }

    @Test
    void shouldRejectInvalidApiKey()
    {
        given().header("X-API-Key", "invalid-api-key")
                .when()
                .get("/api/users")
                .then()
                .statusCode(401)
                .contentType("application/problem+json")
                .header("WWW-Authenticate", "ApiKey")
                .body("status", equalTo(401))
                .body("detail", equalTo("Missing or invalid API key"));
    }

    private static void create(String username, String email, String firstName)
    {
        ApiClient.api()
                .contentType(ContentType.JSON)
                .body(
                        Map.of(
                                "username",
                                username,
                                "email",
                                email,
                                "password",
                                "securePassword123",
                                "firstName",
                                firstName,
                                "lastName",
                                "Doe",
                                "dateOfBirth",
                                "1982-03-28"))
                .when()
                .post("/api/users")
                .then()
                .statusCode(201);
    }
}
