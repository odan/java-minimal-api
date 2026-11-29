package com.odan.infrastructure.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PasswordHasherTest
{

    private static final String PASSWORD = "securePassword123";

    private static final String BCRYPT_2A = "$2a$05$kVNDrnYKvbNr5AIcxNzeIuRcyIF5cZk6UrwHGxENbxP5dVv.WQM/G";

    private static final String BCRYPT_2Y = "$2y$05$kVNDrnYKvbNr5AIcxNzeIuRcyIF5cZk6UrwHGxENbxP5dVv.WQM/G";

    @Test
    void shouldMatchBcrypt()
    {
        var hasher = new PasswordHasher();
        assertTrue(hasher.matches("5.rApO%5jA", BCRYPT_2A));
        assertTrue(hasher.matches("5.rApO%5jA", BCRYPT_2Y));
        assertFalse(hasher.matches("wrong-password", BCRYPT_2A));
    }

    @Test
    void shouldWriteBcrypt2a()
    {
        var hasher = new PasswordHasher();
        var hashed = hasher.hash(PASSWORD);
        assertEquals(60, hashed.length());
        assertTrue(hashed.startsWith("$2a$12$"));
        assertTrue(hasher.matches(PASSWORD, hashed));
        assertFalse(hasher.matches("wrong-password", hashed));
    }
}
