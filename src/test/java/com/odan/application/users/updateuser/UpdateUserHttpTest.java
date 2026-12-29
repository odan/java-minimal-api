package com.odan.application.users.updateuser;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.*;

import com.odan.testing.ApiClient;
import com.odan.testing.HttpTestExtension;
import com.odan.testing.TestClock;
import com.odan.testing.TestDatabase;
import io.restassured.http.ContentType;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(HttpTestExtension.class)
final class UpdateUserHttpTest
{
    @BeforeEach
    void setUp()
    {
        TestDatabase.clearUsers();
        TestClock.set("2023-12-31T00:00:00Z");
    }

    @Test
    void shouldUpdateProfileFieldsOnly()
    {
        TestDatabase.insertUser("max", "max@example.com");
        var before = TestDatabase.user("max");

        ApiClient.api().contentType(ContentType.JSON)
                .body(
                        Map.of(
                                "firstName",
                                "Max",
                                "lastName",
                                "Payne",
                                "dateOfBirth",
                                "1982-03-28",
                                "username",
                                "other",
                                "email",
                                "other@example.com",
                                "password",
                                "newPassword",
                                "role",
                                "Admin"))
                .when().patch("/api/users/1")
                .then().statusCode(204);

        var stored = TestDatabase.user("max");
        assertNotNull(stored);
        assertEquals("Max", stored.firstName());
        assertEquals("Payne", stored.lastName());
        assertEquals(LocalDate.of(1982, 3, 28), stored.dateOfBirth());
        assertEquals(before.email(), stored.email());
        assertEquals(before.password(), stored.password());
        assertEquals(before.role(), stored.role());
    }

    @Test
    void shouldReturnNotFoundWhenMissing()
    {
        ApiClient.api().contentType(ContentType.JSON).body(Map.of("firstName", "Ghost"))
                .when().patch("/api/users/99")
                .then().statusCode(404)
                .body("type", equalTo("about:blank"))
                .body("title", equalTo("Not Found"))
                .body("status", equalTo(404))
                .body("detail", equalTo("User not found"));
    }

    @Test
    void shouldReturnNotFoundWhenEmptyPatchTargetsMissingUser()
    {
        ApiClient.api().contentType(ContentType.JSON).body(Map.of())
                .when().patch("/api/users/99")
                .then().statusCode(404)
                .body("detail", equalTo("User not found"));
    }

    @Test
    void shouldReturnBadRequestForNonIntegerId()
    {
        ApiClient.api().when().patch("/api/users/abc")
                .then().statusCode(400)
                .body("type", equalTo("about:blank"))
                .body("errors.id", hasItem("TYPE_CONVERSION_FAILED"));
    }

    @Test
    void shouldLeaveOmittedFieldsUnchanged()
    {
        TestDatabase.insertUser("max", "max@example.com");
        ApiClient.api().contentType(ContentType.JSON)
                .body(
                        Map.of(
                                "firstName",
                                "Max",
                                "lastName",
                                "Payne",
                                "dateOfBirth",
                                "1982-03-28"))
                .when().patch("/api/users/1")
                .then().statusCode(204);
        var before = TestDatabase.user("max");

        ApiClient.api().contentType(ContentType.JSON).body(Map.of("firstName", "Anna"))
                .when().patch("/api/users/1")
                .then().statusCode(204);

        var after = TestDatabase.user("max");
        assertEquals("Anna", after.firstName());
        assertEquals(before.lastName(), after.lastName());
        assertEquals(before.dateOfBirth(), after.dateOfBirth());
        assertEquals(before.email(), after.email());
    }

    @Test
    void shouldRejectBlankNames()
    {
        TestDatabase.insertUser("max", null);
        ApiClient.api().contentType(ContentType.JSON).body(
                Map.of(
                        "firstName",
                        "",
                        "lastName",
                        " "))
                .when().patch("/api/users/1")
                .then().statusCode(400)
                .body("errors.firstName", hasItem("Required"))
                .body("errors.lastName", hasItem("Required"));
    }

    @Test
    void shouldIgnoreExplicitlyNullFields()
    {
        TestDatabase.insertUser("max", "max@example.com");
        ApiClient.api().contentType(ContentType.JSON)
                .body(
                        Map.of(
                                "firstName",
                                "Max",
                                "lastName",
                                "Payne",
                                "dateOfBirth",
                                "1982-03-28"))
                .when().patch("/api/users/1")
                .then().statusCode(204);
        var before = TestDatabase.user("max");

        var body = new LinkedHashMap<String, Object>();
        body.put("firstName", null);
        body.put("lastName", null);
        body.put("dateOfBirth", null);

        ApiClient.api().contentType(ContentType.JSON)
                .body(body)
                .when().patch("/api/users/1")
                .then().statusCode(204);

        assertEquals(before, TestDatabase.user("max"));
    }

    @Test
    void shouldAcceptEmptyPatchWithoutChangingUser()
    {
        TestDatabase.insertUser("max", "max@example.com");
        var before = TestDatabase.user("max");

        ApiClient.api().contentType(ContentType.JSON).body(Map.of())
                .when().patch("/api/users/1")
                .then().statusCode(204);

        assertEquals(before, TestDatabase.user("max"));
    }

    @Test
    void shouldRejectUnderageDateOfBirth()
    {
        TestDatabase.insertUser("max", null);
        ApiClient.api().contentType(ContentType.JSON).body(Map.of("dateOfBirth", "2006-01-01"))
                .when().patch("/api/users/1")
                .then().statusCode(400)
                .body("errors.dateOfBirth", hasItem("Must be over 18 years old"));
    }
}
