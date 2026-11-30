package com.odan.application.users.createuser;

import com.google.inject.Inject;
import com.odan.infrastructure.security.PasswordHasher;
import com.odan.infrastructure.table.UsersTable;
import org.jooq.DSLContext;

public final class CreateUserRepository
{

    private final DSLContext dsl;

    private final PasswordHasher passwords;

    @Inject
    public CreateUserRepository(DSLContext dsl, PasswordHasher passwords)
    {
        this.dsl = dsl;
        this.passwords = passwords;
    }

    public boolean existsUsername(String username)
    {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("username");
        }
        var users = new UsersTable();
        return dsl.fetchExists(dsl.selectOne().from(users).where(users.username.eq(username)));
    }

    public long insertUser(CreateUserRequest request)
    {
        if (request.username == null || request.username.isBlank()) {
            throw new IllegalArgumentException("username");
        }
        var users = new UsersTable();
        var id = dsl.insertInto(users)
                .set(users.username, request.username)
                .set(users.email, request.email)
                .set(users.password, passwords.hash(request.password))
                .set(users.firstName, request.firstName)
                .set(users.lastName, request.lastName)
                .set(users.dateOfBirth, request.dateOfBirth)
                .set(users.role, request.role)
                .returningResult(users.id)
                .fetchOne(users.id);
        if (id == null) {
            throw new IllegalStateException("Insert did not return an id");
        }
        return id;
    }
}
