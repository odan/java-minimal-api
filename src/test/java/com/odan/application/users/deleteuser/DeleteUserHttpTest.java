package com.odan.application.users.deleteuser;

import static org.hamcrest.Matchers.equalTo;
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
    void shouldReturnEmptyNotFoundWhenMissing()
    {
        ApiClient.api()
                .when()
                .delete("/api/users/99")
                .then()
                .statusCode(404)
                .body(equalTo(""));
    }
}
