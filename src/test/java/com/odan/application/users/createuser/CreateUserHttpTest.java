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
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(HttpTestExtension.class)
class CreateUserHttpTest
{

    private static final Map<String, Object> VALID_USER = Map.of(
            "username",
            "john",
            "email",
            "john@example.com",
            "password",
            "securePassword123",
            "firstName",
            "John",
            "lastName",
            "Doe",
            "dateOfBirth",
            "1982-03-28");

    @BeforeEach
    void setUp()
    {
        TestDatabase.clearUsers();
        TestClock.set("2023-12-31T00:00:00Z");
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
                .body(
                        Map.of(
                                "username",
                                "admin",
                                "dateOfBirth",
                                "1982-03-28"))
                .when()
                .post("/api/users")
                .then()
                .statusCode(400)
                .body("type", equalTo("about:blank"))
                .body("title", equalTo("Bad Request"))
                .body("status", equalTo(400))
                .body("errors.email", hasItem("Required"))
                .body("errors.password", hasItem("Required"))
                .body("errors.firstName", hasItem("Required"))
                .body("errors.lastName", hasItem("Required"))
                .body("errors.size()", equalTo(4));
    }

    @Test
    void shouldRejectUsernameWithSpaces()
    {
        ApiClient.api()
                .contentType(ContentType.JSON)
                .body(
                        Map.of(
                                "username",
                                " john doe ",
                                "email",
                                "john@example.com",
                                "password",
                                "securePassword123",
                                "firstName",
                                "John",
                                "lastName",
                                "Doe",
                                "dateOfBirth",
                                "1982-03-28"))
                .when()
                .post("/api/users")
                .then()
                .statusCode(400)
                .body("errors.username", hasItem("Username must not contain spaces."));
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

        ApiClient.api()
                .contentType(ContentType.JSON)
                .body(
                        Map.of(
                                "username",
                                "kid",
                                "email",
                                "kid@example.com",
                                "password",
                                "securePassword123",
                                "firstName",
                                "Kid",
                                "lastName",
                                "Doe",
                                "dateOfBirth",
                                "2006-01-01"))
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
                .body(
                        Map.of(
                                "username",
                                "kid",
                                "email",
                                "kid@example.com",
                                "password",
                                "securePassword123",
                                "firstName",
                                "Kid",
                                "lastName",
                                "Doe",
                                "dateOfBirth",
                                "2006-01-01"))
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
