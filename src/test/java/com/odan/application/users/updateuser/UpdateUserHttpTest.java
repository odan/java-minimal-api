package com.odan.application.users.updateuser;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.odan.infrastructure.security.PasswordHasher;
import com.odan.testing.ApiClient;
import com.odan.testing.HttpTestExtension;
import com.odan.testing.TestClock;
import com.odan.testing.TestDatabase;
import io.restassured.http.ContentType;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(HttpTestExtension.class)
class UpdateUserHttpTest
{

    @BeforeEach
    void clear()
    {
        TestDatabase.clearUsers();
    }

    @Test
    void shouldUpdateUsernameAndEmail()
    {
        TestDatabase.insertUser("max", null);

        ApiClient.api()
                .contentType(ContentType.JSON)
                .body("""
                        {
                          "username": "sally",
                          "email": "sally@example.com"
                        }
                        """)
                .when()
                .patch("/api/users/1")
                .then()
                .statusCode(204);

        ApiClient.api()
                .when()
                .get("/api/users")
                .then()
                .statusCode(200)
                .body("users[0].username", equalTo("sally"))
                .body("users[0].email", equalTo("sally@example.com"));
    }

    @Test
    void shouldReturnNoContentWhenMissing()
    {
        ApiClient.api()
                .contentType(ContentType.JSON)
                .body("""
                        {
                          "username": "ghost"
                        }
                        """)
                .when()
                .patch("/api/users/99")
                .then()
                .statusCode(204);
    }

    @Test
    void shouldRejectTakenUsername()
    {
        TestDatabase.insertUser("max", null);
        TestDatabase.insertUser("sally", null);

        ApiClient.api()
                .contentType(ContentType.JSON)
                .body("""
                        {
                          "username": "sally"
                        }
                        """)
                .when()
                .patch("/api/users/1")
                .then()
                .statusCode(400)
                .body("errors.username", hasItem("Username already taken"));
    }

    @Test
    void shouldReturnBadRequestForNonIntegerId()
    {
        ApiClient.api()
                .when()
                .patch("/api/users/abc")
                .then()
                .statusCode(400)
                .body("type", equalTo("about:blank"))
                .body("title", equalTo("Bad Request"))
                .body("status", equalTo(400))
                .body("errors.id", hasItem("TYPE_CONVERSION_FAILED"));
    }

    @Test
    void shouldUpdateOtherFields()
    {
        TestClock.set("2023-12-31T00:00:00Z");
        TestDatabase.insertUser("max", "max@example.com");

        ApiClient.api()
                .contentType(ContentType.JSON)
                .body("""
                        {
                          "username": "max",
                          "email": "max@example.com",
                          "password": "securePassword123",
                          "firstName": "Max",
                          "lastName": "Payne",
                          "dateOfBirth": "1982-03-28",
                          "role": "Admin"
                        }
                        """)
                .when()
                .patch("/api/users/1")
                .then()
                .statusCode(204);

        var stored = TestDatabase.user("max");
        assertNotNull(stored);
        assertEquals("max@example.com", stored.email());
        assertEquals("Max", stored.firstName());
        assertEquals("Payne", stored.lastName());
        assertEquals(LocalDate.parse("1982-03-28"), stored.dateOfBirth());
        assertEquals("Admin", stored.role());
        assertNotNull(stored.password());
        assertTrue(stored.password().startsWith("$2a$12$"));
        assertNotEquals("securePassword123", stored.password());
        assertTrue(new PasswordHasher().matches("securePassword123", stored.password()));
    }

    @Test
    void shouldLeaveOmittedFieldsUnchanged()
    {
        TestClock.set("2023-12-31T00:00:00Z");
        TestDatabase.insertUser("max", "max@example.com");

        ApiClient.api()
                .contentType(ContentType.JSON)
                .body("""
                        {
                          "username": "max",
                          "password": "securePassword123",
                          "firstName": "Max",
                          "lastName": "Payne",
                          "dateOfBirth": "1982-03-28",
                          "role": "Admin"
                        }
                        """)
                .when()
                .patch("/api/users/1")
                .then()
                .statusCode(204);

        var before = TestDatabase.user("max");

        ApiClient.api()
                .contentType(ContentType.JSON)
                .body("""
                        {
                          "username": "maxwell"
                        }
                        """)
                .when()
                .patch("/api/users/1")
                .then()
                .statusCode(204);

        var after = TestDatabase.user("maxwell");
        assertNotNull(before);
        assertNotNull(after);
        assertEquals(before.email(), after.email());
        assertEquals(before.password(), after.password());
        assertEquals(before.firstName(), after.firstName());
        assertEquals(before.lastName(), after.lastName());
        assertEquals(before.dateOfBirth(), after.dateOfBirth());
        assertEquals(before.role(), after.role());
    }

    @Test
    void shouldRejectInvalidOtherFields()
    {
        TestDatabase.insertUser("max", null);

        ApiClient.api()
                .contentType(ContentType.JSON)
                .body("""
                        {
                          "username": "max",
                          "password": "short",
                          "firstName": "",
                          "lastName": "",
                          "role": ""
                        }
                        """)
                .when()
                .patch("/api/users/1")
                .then()
                .statusCode(400)
                .body("errors.password", hasItem("Password must be at least 8 characters long."))
                .body("errors.firstName", hasItem("Required"))
                .body("errors.lastName", hasItem("Required"))
                .body("errors.role", hasItem("Required"));
    }

    @Test
    void shouldUpdateEmailWithoutUsername()
    {
        TestDatabase.insertUser("max", "max@example.com");

        ApiClient.api().contentType(ContentType.JSON)
                .body("{\"email\":\"new@example.com\"}")
                .when().patch("/api/users/1")
                .then().statusCode(204);

        assertEquals("new@example.com", TestDatabase.user("max").email());
    }

    @Test
    void shouldIgnoreExplicitlyNullFields()
    {
        TestDatabase.insertUser("max", "max@example.com");

        ApiClient.api().contentType(ContentType.JSON)
                .body("""
                        {"email":"max@example.com","firstName":"Max","lastName":"Payne",
                         "dateOfBirth":"1982-03-28","role":"Admin"}
                        """)
                .when().patch("/api/users/1")
                .then().statusCode(204);

        ApiClient.api().contentType(ContentType.JSON)
                .body("{\"email\":null,\"firstName\":null,\"lastName\":null,\"dateOfBirth\":null,\"role\":null}")
                .when().patch("/api/users/1")
                .then().statusCode(204);

        var stored = TestDatabase.user("max");
        assertNotNull(stored);
        assertEquals("max@example.com", stored.email());
        assertEquals("Max", stored.firstName());
        assertEquals("Payne", stored.lastName());
        assertEquals(LocalDate.of(1982, 3, 28), stored.dateOfBirth());
        assertEquals("Admin", stored.role());
    }

    @Test
    void shouldAcceptEmptyPatchWithoutChangingUser()
    {
        TestDatabase.insertUser("max", "max@example.com");
        var before = TestDatabase.user("max");

        ApiClient.api().contentType(ContentType.JSON).body("{}")
                .when().patch("/api/users/1")
                .then().statusCode(204);

        assertEquals(before, TestDatabase.user("max"));
    }

    @Test
    void shouldRejectUnderageDateOfBirth()
    {
        TestClock.set("2023-12-31T00:00:00Z");
        TestDatabase.insertUser("max", null);

        ApiClient.api()
                .contentType(ContentType.JSON)
                .body("""
                        {
                          "username": "max",
                          "dateOfBirth": "2006-01-01"
                        }
                        """)
                .when()
                .patch("/api/users/1")
                .then()
                .statusCode(400)
                .body("errors.dateOfBirth", hasItem("Must be over 18 years old"));
    }
}
