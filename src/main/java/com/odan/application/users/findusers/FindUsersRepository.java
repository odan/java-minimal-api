package com.odan.application.users.findusers;

import com.google.inject.Inject;
import com.odan.infrastructure.table.UsersTable;
import java.util.ArrayList;
import java.util.List;
import org.jooq.DSLContext;

public final class FindUsersRepository
{

    private final DSLContext dsl;

    @Inject
    public FindUsersRepository(DSLContext dsl)
    {
        this.dsl = dsl;
    }

    public List<FindUsersRow> findUsers()
    {
        var users = new UsersTable();
        var rows = new ArrayList<FindUsersRow>();
        for (var record : dsl.select(users.id, users.username, users.email).from(users).orderBy(users.id).fetch()) {
            var row = new FindUsersRow();
            row.id = record.get(users.id);
            row.username = record.get(users.username);
            row.email = record.get(users.email);
            rows.add(row);
        }
        return rows;
    }
}
