package com.odan.infrastructure.persistence;

import org.jooq.DSLContext;

public interface Transaction extends AutoCloseable
{

    DSLContext dsl();

    void commit();

    void rollback();

    @Override
    void close();
}
