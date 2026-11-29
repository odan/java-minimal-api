package com.odan.application.users.getuser;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;

import com.odan.testing.ApiClient;
import com.odan.testing.HttpTestExtension;
import com.odan.testing.TestDatabase;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(HttpTestExtension.class)
class GetUserHttpTest
{

    @BeforeEach
    void clear()
    {
        TestDatabase.clearUsers();
    }

    @Test
    void shouldReadUser()
    {
        TestDatabase.insertUser("max", "max@example.com");

        ApiClient.api()
                .when()
                .get("/api/users/1")
                .then()
                .statusCode(200)
                .body("userId", equalTo(1))
                .body("userName", equalTo("max"))
                .body("$", not(Matchers.hasKey("username")));
    }

    @Test
    void shouldReturnServerErrorWhenMissing()
    {
        ApiClient.api()
                .when()
                .get("/api/users/99")
                .then()
                .statusCode(500)
                .body("title", equalTo("Server error"))
                .body("status", equalTo(500))
                .body("detail", equalTo("An unexpected error occurred"));
    }

    @Test
    void shouldReturnNotFoundForNonIntegerId()
    {
        ApiClient.api()
                .when()
                .get("/api/users/abc")
                .then()
                .statusCode(404)
                .body(equalTo(""));
    }
}
