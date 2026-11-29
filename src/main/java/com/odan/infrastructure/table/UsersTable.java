package com.odan.infrastructure.table;

import java.time.LocalDateTime;
import org.jooq.Name;
import org.jooq.Record;
import org.jooq.Table;
import org.jooq.TableField;
import org.jooq.impl.DSL;
import org.jooq.impl.SQLDataType;
import org.jooq.impl.TableImpl;

public final class UsersTable extends TableImpl<Record>
{

    public final TableField<Record, Integer> id;

    public final TableField<Record, String> username;

    public final TableField<Record, String> email;

    public final TableField<Record, LocalDateTime> createdAt;

    public UsersTable()
    {
        this(DSL.name("users"), null);
    }

    private UsersTable(Name alias, Table<Record> aliased)
    {
        super(alias, null, aliased, null, DSL.comment(""));
        id = createField(DSL.name("id"), SQLDataType.INTEGER);
        username = createField(DSL.name("username"), SQLDataType.VARCHAR);
        email = createField(DSL.name("email"), SQLDataType.VARCHAR);
        createdAt = createField(DSL.name("created_at"), SQLDataType.LOCALDATETIME);
    }

    @Override
    public UsersTable as(String alias)
    {
        return new UsersTable(DSL.name(alias), this);
    }

    @Override
    public UsersTable as(Name alias)
    {
        return new UsersTable(alias, this);
    }
}
