package com.odan.application.users.updateuser;

import static org.hamcrest.Matchers.equalTo;

import com.odan.testing.ApiClient;
import com.odan.testing.HttpTestExtension;
import com.odan.testing.TestDatabase;
import io.restassured.http.ContentType;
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
                .put("/api/users/1")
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
                .put("/api/users/99")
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
                .put("/api/users/1")
                .then()
                .statusCode(400)
                .body("errors.username", org.hamcrest.Matchers.hasItem("Username already taken"));
    }
}
