package com.odan.infrastructure.security;

import at.favre.lib.crypto.bcrypt.BCrypt;
import com.google.inject.Inject;
import com.google.inject.Singleton;

@Singleton
public final class PasswordHasher
{

    private static final int COST = 12;

    private final BCrypt.Hasher hasher = BCrypt.withDefaults();

    private final BCrypt.Verifyer verifyer = BCrypt.verifyer();

    @Inject
    public PasswordHasher()
    {
    }

    public String hash(String password)
    {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("password");
        }

        return hasher.hashToString(COST, password.toCharArray());
    }

    public boolean matches(String password, String hashedPassword)
    {
        if (password == null || hashedPassword == null || hashedPassword.isEmpty()) {
            return false;
        }

        return verifyer.verify(password.toCharArray(), hashedPassword.toCharArray()).verified;
    }
}
