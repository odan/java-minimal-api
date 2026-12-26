package com.odan.infrastructure.table;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import org.jooq.Name;
import org.jooq.Record;
import org.jooq.Table;
import org.jooq.TableField;
import org.jooq.impl.DSL;
import org.jooq.impl.SQLDataType;
import org.jooq.impl.TableImpl;

public final class UsersTable extends TableImpl<Record>
{

    public final TableField<Record, Long> id;

    public final TableField<Record, String> username;

    public final TableField<Record, String> email;

    public final TableField<Record, String> password;

    public final TableField<Record, String> firstName;

    public final TableField<Record, String> lastName;

    public final TableField<Record, LocalDate> dateOfBirth;

    public final TableField<Record, String> role;

    public final TableField<Record, OffsetDateTime> createdAt;

    public UsersTable()
    {
        this(DSL.name("users"), null);
    }

    private UsersTable(Name alias, Table<Record> aliased)
    {
        super(alias, null, aliased, null, DSL.comment(""));
        id = createField(DSL.name("id"), SQLDataType.BIGINT);
        username = createField(DSL.name("username"), SQLDataType.VARCHAR);
        email = createField(DSL.name("email"), SQLDataType.VARCHAR);
        password = createField(DSL.name("password"), SQLDataType.VARCHAR);
        firstName = createField(DSL.name("first_name"), SQLDataType.VARCHAR);
        lastName = createField(DSL.name("last_name"), SQLDataType.VARCHAR);
        dateOfBirth = createField(DSL.name("date_of_birth"), SQLDataType.LOCALDATE);
        role = createField(DSL.name("role"), SQLDataType.VARCHAR);
        createdAt = createField(DSL.name("created_at"), SQLDataType.TIMESTAMPWITHTIMEZONE);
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
