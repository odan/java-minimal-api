package com.odan.application.users.updateuser;

import com.google.inject.Inject;
import com.odan.infrastructure.exception.NotFoundException;
import com.odan.infrastructure.table.Tables;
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

    public boolean existsUserId(long id)
    {
        var users = Tables.Users;

        return database.fetchExists(database.selectOne().from(users).where(users.id.eq(id)));
    }

    public void updateUser(long id, UpdateUserRequest request)
    {
        var users = Tables.Users;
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

        if (database.update(users).set(updates).where(users.id.eq(id)).execute() == 0) {
            throw new NotFoundException("User not found");
        }
    }
}
