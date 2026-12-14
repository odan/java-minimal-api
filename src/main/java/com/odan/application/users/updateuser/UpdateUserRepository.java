package com.odan.application.users.updateuser;

import com.google.inject.Inject;
import com.odan.infrastructure.table.UsersTable;
import java.util.LinkedHashMap;
import org.jooq.DSLContext;
import org.jooq.Field;

public final class UpdateUserRepository
{
    private final DSLContext database;

    @Inject
    public UpdateUserRepository(DSLContext database)
    {
        this.database = database;
    }

    public void updateUser(long id, UpdateUserRequest request)
    {
        var users = new UsersTable();
        var updates = new LinkedHashMap<Field<?>, Object>();

        if (request.firstName != null) {
            updates.put(users.firstName, request.firstName);
        }

        if (request.lastName != null) {
            updates.put(users.lastName, request.lastName);
        }

        if (request.dateOfBirth != null) {
            updates.put(users.dateOfBirth, request.dateOfBirth);
        }

        if (updates.isEmpty()) {
            return;
        }

        database.update(users).set(updates).where(users.id.eq(id)).execute();
    }
}
