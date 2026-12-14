package com.odan.application.health;

import com.google.inject.Inject;
import org.jooq.DSLContext;

public final class HealthRepository
{

    private final DSLContext dsl;

    @Inject
    public HealthRepository(DSLContext dsl)
    {
        this.dsl = dsl;
    }

    public void checkConnection()
    {
        var value = dsl.selectOne().fetchOne(0, Integer.class);

        if (value == null || value != 1) {
            throw new IllegalStateException("Database health check failed");
        }
    }
}
