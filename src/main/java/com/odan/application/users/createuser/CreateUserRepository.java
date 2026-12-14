package com.odan.application.users.createuser;

import com.google.inject.Inject;
import com.odan.infrastructure.table.UsersTable;
import org.jooq.DSLContext;

public final class CreateUserRepository
{

    private final DSLContext dsl;

    @Inject
    public CreateUserRepository(DSLContext dsl)
    {
        this.dsl = dsl;
    }

    public boolean existsUsername(String username)
    {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("username");
        }

        var users = new UsersTable();

        return dsl.fetchExists(dsl.selectOne().from(users).where(users.username.eq(username)));
    }

    public long insertUser(CreateUser user)
    {
        if (user.username == null || user.username.isBlank()) {
            throw new IllegalArgumentException("username");
        }

        var users = new UsersTable();
        var id = dsl.insertInto(users)
                .set(users.username, user.username)
                .set(users.email, user.email)
                .set(users.password, user.passwordHash)
                .set(users.firstName, user.firstName)
                .set(users.lastName, user.lastName)
                .set(users.dateOfBirth, user.dateOfBirth)
                .set(users.role, user.role)
                .returningResult(users.id)
                .fetchOne(users.id);

        if (id == null) {
            throw new IllegalStateException("Insert did not return an id");
        }

        return id;
    }
}
