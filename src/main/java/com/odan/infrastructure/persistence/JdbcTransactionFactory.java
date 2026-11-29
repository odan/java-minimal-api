package com.odan.infrastructure.persistence;

import com.google.inject.Inject;
import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.jooq.Configuration;
import org.jooq.DSLContext;
import org.jooq.impl.DSL;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class JdbcTransactionFactory implements TransactionFactory
{

    private static final Logger logger = LoggerFactory.getLogger(JdbcTransactionFactory.class);

    private final DataSource dataSource;

    private final DSLContext dsl;

    @Inject
    public JdbcTransactionFactory(DataSource dataSource, DSLContext dsl)
    {
        this.dataSource = dataSource;
        this.dsl = dsl;
    }

    @Override
    public Transaction begin()
    {
        try {
            var connection = dataSource.getConnection();
            connection.setAutoCommit(false);
            return new JdbcTransaction(connection, dsl.configuration());
        } catch (SQLException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private static final class JdbcTransaction implements Transaction
    {

        private final Connection connection;

        private final DSLContext dsl;

        private boolean finished;

        private JdbcTransaction(Connection connection, Configuration configuration)
        {
            this.connection = connection;
            this.dsl = DSL.using(configuration.derive(connection));
        }

        @Override
        public DSLContext dsl()
        {
            return dsl;
        }

        @Override
        public void commit()
        {
            try {
                connection.commit();
                finished = true;
            } catch (SQLException exception) {
                throw new IllegalStateException(exception);
            }
        }

        @Override
        public void rollback()
        {
            if (finished) {
                return;
            }
            try {
                connection.rollback();
                finished = true;
            } catch (SQLException exception) {
                logger.error("Rollback failed", exception);
            }
        }

        @Override
        public void close()
        {
            rollback();
            try {
                connection.close();
            } catch (SQLException exception) {
                logger.error("Failed to close connection", exception);
            }
        }
    }
}
