package com.odan.application.users.updateuser;

import com.google.inject.Inject;
import com.odan.infrastructure.security.PasswordHasher;
import com.odan.infrastructure.table.UsersTable;
import org.jooq.DSLContext;

public final class UpdateUserRepository
{

    private final DSLContext dsl;

    private final PasswordHasher passwords;

    @Inject
    public UpdateUserRepository(DSLContext dsl, PasswordHasher passwords)
    {
        this.dsl = dsl;
        this.passwords = passwords;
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

    public int updateUser(int id, UpdateUserRequest request)
    {
        if (request.username == null || request.username.isBlank()) {
            throw new IllegalArgumentException("username");
        }
        var users = new UsersTable();
        var update = dsl.update(users).set(users.username, request.username).set(users.email, request.email);
        if (request.password != null) {
            update = update.set(users.password, passwords.hash(request.password));
        }
        if (request.firstName != null) {
            update = update.set(users.firstName, request.firstName);
        }
        if (request.lastName != null) {
            update = update.set(users.lastName, request.lastName);
        }
        if (request.dateOfBirth != null) {
            update = update.set(users.dateOfBirth, request.dateOfBirth);
        }
        if (request.role != null) {
            update = update.set(users.role, request.role);
        }
        return update.where(users.id.eq(id)).execute();
    }
}
