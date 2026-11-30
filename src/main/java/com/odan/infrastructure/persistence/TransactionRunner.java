package com.odan.infrastructure.persistence;

import com.google.inject.Inject;
import java.util.function.Function;
import org.jooq.DSLContext;
import org.jooq.impl.DSL;

public final class TransactionRunner
{

    private final DSLContext database;

    @Inject
    public TransactionRunner(DSLContext database)
    {
        this.database = database;
    }

    public <T> T execute(Function<DSLContext, T> callback)
    {
        return database.transactionResult(configuration -> callback.apply(DSL.using(configuration)));
    }
}
