package com.odan.application.users.deleteuser;

import com.google.inject.Inject;
import com.odan.infrastructure.exception.NotFoundException;
import com.odan.infrastructure.table.UsersTable;
import org.jooq.DSLContext;

public final class DeleteUserRepository
{

    private final DSLContext dsl;

    @Inject
    public DeleteUserRepository(DSLContext dsl)
    {
        this.dsl = dsl;
    }

    public void deleteUser(long id)
    {
        var users = new UsersTable();

        if (dsl.deleteFrom(users).where(users.id.eq(id)).execute() == 0) {
            throw new NotFoundException("User not found");
        }
    }
}
