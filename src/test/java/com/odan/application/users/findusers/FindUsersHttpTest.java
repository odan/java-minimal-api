package com.odan.application.users.findusers;

import static io.restassured.RestAssured.get;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;

import com.odan.testing.ApiClient;
import com.odan.testing.HttpTestExtension;
import com.odan.testing.TestDatabase;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(HttpTestExtension.class)
class FindUsersHttpTest
{

    @BeforeEach
    void clear()
    {
        TestDatabase.clearUsers();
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
                .body("users[0].email", nullValue())
                .body("users[1].id", equalTo(2))
                .body("users[1].username", equalTo("sally"))
                .body("users[1].email", nullValue());
    }

    @Test
    void shouldRequireApiKey()
    {
        get("/api/users")
                .then()
                .statusCode(401);
    }

    private static void create(String username, String email, String firstName)
    {
        ApiClient.api()
                .contentType(ContentType.JSON)
                .body("""
                        {
                          "username": "%s",
                          "email": "%s",
                          "password": "securePassword123",
                          "firstName": "%s",
                          "lastName": "Doe",
                          "dateOfBirth": "1982-03-28"
                        }
                        """.formatted(username, email, firstName))
                .when()
                .post("/api/users")
                .then()
                .statusCode(201);
    }
}
