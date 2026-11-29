package com.odan.application.users.createuser;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.odan.infrastructure.security.PasswordHasher;
import com.odan.testing.ApiClient;
import com.odan.testing.HttpTestExtension;
import com.odan.testing.TestClock;
import com.odan.testing.TestDatabase;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(HttpTestExtension.class)
class CreateUserHttpTest
{

    private static final String VALID_USER = """
            {
              "username": "john",
              "email": "john@example.com",
              "password": "securePassword123",
              "firstName": "John",
              "lastName": "Doe",
              "dateOfBirth": "1982-03-28"
            }
            """;

    @BeforeEach
    void clear()
    {
        TestDatabase.clearUsers();
    }

    @Test
    void shouldCreateUser()
    {
        ApiClient.api()
                .contentType(ContentType.JSON)
                .body(VALID_USER)
                .when()
                .post("/api/users")
                .then()
                .statusCode(201)
                .header("Location", "/api/users/1")
                .body("userId", equalTo(1));

        var stored = TestDatabase.password("john");
        assertNotNull(stored);
        assertTrue(stored.startsWith("$2a$12$"));
        assertNotEquals("securePassword123", stored);
        assertFalse(stored.contains("securePassword123"));
        var hasher = new PasswordHasher();
        assertTrue(hasher.matches("securePassword123", stored));
        assertFalse(hasher.matches("wrong-password", stored));
    }

    @Test
    void shouldRejectMissingFields()
    {
        ApiClient.api()
                .contentType(ContentType.JSON)
                .body("""
                        {
                          "username": "admin",
                          "dateOfBirth": "1982-03-28"
                        }
                        """)
                .when()
                .post("/api/users")
                .then()
                .statusCode(400)
                .body("type", equalTo("https://tools.ietf.org/html/rfc7231#section-6.5.1"))
                .body("title", equalTo("One or more validation errors occurred."))
                .body("status", equalTo(400))
                .body("instance", equalTo("/api/users"))
                .body("errors.email", hasItem("E-Mail is required."))
                .body("errors.password", hasItem("Password is required."))
                .body("errors.firstName", hasItem("First name is required."))
                .body("errors.lastName", hasItem("Last name is required."))
                .body("errors.size()", equalTo(4));
    }

    @Test
    void shouldRejectDuplicateUsername()
    {
        ApiClient.api().contentType(ContentType.JSON).body(VALID_USER).when().post("/api/users").then().statusCode(201);

        ApiClient.api()
                .contentType(ContentType.JSON)
                .body(VALID_USER)
                .when()
                .post("/api/users")
                .then()
                .statusCode(400)
                .body("errors.username", hasItem("Username already taken"));
    }

    @Test
    void shouldRejectUnderageDateOfBirth()
    {
        TestClock.set("2023-12-31T00:00:00Z");

        ApiClient.api()
                .contentType(ContentType.JSON)
                .body("""
                        {
                          "username": "kid",
                          "email": "kid@example.com",
                          "password": "securePassword123",
                          "firstName": "Kid",
                          "lastName": "Doe",
                          "dateOfBirth": "2006-01-01"
                        }
                        """)
                .when()
                .post("/api/users")
                .then()
                .statusCode(400)
                .body("errors.dateOfBirth", hasItem("Must be over 18 years old"));
    }

    @Test
    void shouldAcceptBirthDateWhenClockMovesForward()
    {
        TestClock.set("2026-11-29T00:00:00Z");

        ApiClient.api()
                .contentType(ContentType.JSON)
                .body("""
                        {
                          "username": "kid",
                          "email": "kid@example.com",
                          "password": "securePassword123",
                          "firstName": "Kid",
                          "lastName": "Doe",
                          "dateOfBirth": "2006-01-01"
                        }
                        """)
                .when()
                .post("/api/users")
                .then()
                .statusCode(201);
    }

    @Test
    void shouldRejectWrongApiKey()
    {
        given()
                .header("X-API-Key", "wrong")
                .contentType(ContentType.JSON)
                .body(VALID_USER)
                .when()
                .post("/api/users")
                .then()
                .statusCode(401)
                .header("WWW-Authenticate", equalTo("ApiKey"));
    }
}
