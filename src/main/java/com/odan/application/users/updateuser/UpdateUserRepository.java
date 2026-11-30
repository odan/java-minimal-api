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
        var assignments = new LinkedHashMap<Field<?>, Object>();
        if (request.username.isPresent()) {
            assignments.put(users.username, request.username.get());
        }
        if (request.email.isPresent()) {
            assignments.put(users.email, request.email.get());
        }
        if (request.password.isPresent()) {
            assignments.put(users.password, passwords.hash(request.password.get()));
        }
        if (request.firstName.isPresent()) {
            assignments.put(users.firstName, request.firstName.get());
        }
        if (request.lastName.isPresent()) {
            assignments.put(users.lastName, request.lastName.get());
        }
        if (request.dateOfBirth.isPresent()) {
            assignments.put(users.dateOfBirth, request.dateOfBirth.get());
        }
        if (request.role.isPresent()) {
            assignments.put(users.role, request.role.get());
        }
        if (assignments.isEmpty()) {
            return;
        }

        database.update(users).set(assignments).where(users.id.eq(id)).execute();
    }
}
