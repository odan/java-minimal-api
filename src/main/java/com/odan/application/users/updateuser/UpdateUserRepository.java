package com.odan.application.users.updateuser;

import com.google.inject.Inject;
import com.odan.infrastructure.security.PasswordHasher;
import com.odan.infrastructure.table.UsersTable;
import java.util.LinkedHashMap;
import org.jooq.DSLContext;
import org.jooq.Field;

public final class UpdateUserRepository
{
    private final DSLContext database;

    private final PasswordHasher passwords;

    @Inject
    public UpdateUserRepository(DSLContext database, PasswordHasher passwords)
    {
        this.database = database;
        this.passwords = passwords;
    }

    public boolean existsUsername(String username, long exceptId)
    {
        var users = new UsersTable();

        return database.fetchExists(
                database.selectOne().from(users).where(users.username.eq(username).and(users.id.ne(exceptId))));
    }

    public void updateUser(long id, UpdateUserRequest request)
    {
        var users = new UsersTable();
        var updates = new LinkedHashMap<Field<?>, Object>();
        if (request.username != null) {
            updates.put(users.username, request.username);
        }
        if (request.email != null) {
            updates.put(users.email, request.email);
        }
        if (request.password != null) {
            updates.put(users.password, passwords.hash(request.password));
        }
        if (request.firstName != null) {
            updates.put(users.firstName, request.firstName);
        }
        if (request.lastName != null) {
            updates.put(users.lastName, request.lastName);
        }
        if (request.dateOfBirth != null) {
            updates.put(users.dateOfBirth, request.dateOfBirth);
        }
        if (request.role != null) {
            updates.put(users.role, request.role);
        }
        if (updates.isEmpty()) {
            return;
        }

        database.update(users).set(updates).where(users.id.eq(id)).execute();
    }
}
