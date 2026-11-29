package com.odan.infrastructure.persistence;

import com.google.inject.Inject;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class DatabaseMigrator
{

    private static final Logger logger = LoggerFactory.getLogger(DatabaseMigrator.class);

    private final DataSource dataSource;

    @Inject
    public DatabaseMigrator(DataSource dataSource)
    {
        this.dataSource = dataSource;
    }

    public void migrate()
    {
        try {
            var flyway = Flyway.configure()
                    .dataSource(dataSource)
                    .locations("classpath:infrastructure/migrations")
                    .sqlMigrationPrefix("")
                    .sqlMigrationSeparator("_")
                    .table("schema_migrations")
                    .baselineOnMigrate(true)
                    .load();

            var result = flyway.migrate();
            for (var migration : result.migrations) {
                logger.info("Applied database script {}", migration.version);
            }

            logger.info("Database migration completed");
        } catch (RuntimeException exception) {
            logger.error("Database migration failed", exception);
            throw exception;
        }
    }
}
