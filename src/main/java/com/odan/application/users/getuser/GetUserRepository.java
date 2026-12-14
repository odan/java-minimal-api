package com.odan.application.users.getuser;

import com.google.inject.Inject;
import com.odan.infrastructure.exception.NotFoundException;
import com.odan.infrastructure.table.UsersTable;
import org.jooq.DSLContext;

public final class GetUserRepository
{

    private final DSLContext dsl;

    @Inject
    public GetUserRepository(DSLContext dsl)
    {
        this.dsl = dsl;
    }

    public GetUserByIdRow getUserById(long id)
    {
        var users = new UsersTable();
        var record = dsl.select(users.id, users.username).from(users).where(users.id.eq(id)).fetchOne();

        if (record == null) {
            throw new NotFoundException("User not found");
        }

        var row = new GetUserByIdRow();
        row.id = record.get(users.id);
        row.username = record.get(users.username);

        return row;
    }
}
