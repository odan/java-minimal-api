package com.odan.application.users.deleteuser;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;

import com.odan.testing.ApiClient;
import com.odan.testing.HttpTestExtension;
import com.odan.testing.TestDatabase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(HttpTestExtension.class)
class DeleteUserHttpTest
{

    @BeforeEach
    void clear()
    {
        TestDatabase.clearUsers();
    }

    @Test
    void shouldDeleteUser()
    {
        TestDatabase.insertUser("max", null);

        ApiClient.api()
                .when()
                .delete("/api/users/1")
                .then()
                .statusCode(204);

        ApiClient.api()
                .when()
                .get("/api/users")
                .then()
                .statusCode(200)
                .body("users", hasSize(0));
    }

    @Test
    void shouldReturnNotFoundWhenMissing()
    {
        ApiClient.api()
                .when()
                .delete("/api/users/99")
                .then()
                .statusCode(404)
                .body("type", equalTo("rfc9110#section-15.5.5"))
                .body("title", equalTo("Not found"))
                .body("status", equalTo(404))
                .body("detail", equalTo("User not found"))
                .body("instance", equalTo("/api/users/99"));
    }

    @Test
    void shouldReturnBadRequestForNonIntegerId()
    {
        ApiClient.api()
                .when()
                .delete("/api/users/abc")
                .then()
                .statusCode(400)
                .body("type", equalTo("rfc9110#section-15.5.1"))
                .body("title", equalTo("One or more validation errors occurred."))
                .body("status", equalTo(400))
                .body("instance", equalTo("/api/users/abc"))
                .body("errors.id", hasItem("TYPE_CONVERSION_FAILED"));
    }
}
