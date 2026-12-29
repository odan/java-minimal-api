package com.odan.application.users.createuser;

import com.google.inject.Inject;
import com.odan.infrastructure.table.Tables;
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
        var users = Tables.Users;

        return dsl.fetchExists(dsl.selectOne().from(users).where(users.username.eq(username)));
    }

    public long insertUser(CreateUser user)
    {
        var users = Tables.Users;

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
            throw new RuntimeException("Insert did not return an id");
        }

        return id;
    }
}
