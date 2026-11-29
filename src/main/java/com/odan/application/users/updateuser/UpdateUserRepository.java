package com.odan.application.users.updateuser;

import com.google.inject.Inject;
import com.odan.infrastructure.table.UsersTable;
import org.jooq.DSLContext;

public final class UpdateUserRepository
{

    private final DSLContext dsl;

    @Inject
    public UpdateUserRepository(DSLContext dsl)
    {
        this.dsl = dsl;
    }

    public boolean existsUsername(String username, int exceptId)
    {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("username");
        }
        var users = new UsersTable();
        return dsl.fetchExists(
                dsl.selectOne().from(users).where(users.username.eq(username).and(users.id.ne(exceptId))));
    }

    public int updateUser(int id, String username, String email)
    {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("username");
        }
        var users = new UsersTable();
        return dsl.update(users)
                .set(users.username, username)
                .set(users.email, email)
                .where(users.id.eq(id))
                .execute();
    }
}
