package com.odan.application.users.findusers;

import com.google.inject.Inject;
import com.odan.infrastructure.table.UsersTable;
import java.util.List;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.impl.DSL;

public final class FindUsersRepository
{

    private final DSLContext dsl;

    @Inject
    public FindUsersRepository(DSLContext dsl)
    {
        this.dsl = dsl;
    }

    public List<FindUsersRow> findUsers(FindUsersQuery query)
    {
        var users = new UsersTable();

        Condition condition = DSL.noCondition();

        if (query.firstName != null) {
            condition = condition.and(users.firstName.containsIgnoreCase(query.firstName));
        }

        if (query.lastName != null) {
            condition = condition.and(users.lastName.containsIgnoreCase(query.lastName));
        }

        if (query.email != null) {
            condition = condition.and(users.email.containsIgnoreCase(query.email));
        }

        if (query.username != null) {
            condition = condition.and(users.username.containsIgnoreCase(query.username));
        }

        return dsl.select(users.id, users.username, users.email, users.firstName, users.lastName)
                .from(users)
                .where(condition)
                .orderBy(users.id)
                .fetchInto(FindUsersRow.class);
    }
}
