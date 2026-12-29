package com.odan.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.odan.infrastructure.persistence.TransactionRunner;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import io.javalin.Javalin;
import io.javalin.json.JavalinJackson;
import io.javalin.openapi.plugin.OpenApiPlugin;
import io.javalin.openapi.plugin.swagger.SwaggerPlugin;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import java.time.Clock;
import javax.sql.DataSource;
import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.slf4j.LoggerFactory;

public class AppModule extends AbstractModule
{

    static {
        System.setProperty("org.jooq.no-tips", "true");
    }

    @Override
    protected void configure()
    {
        bind(TransactionRunner.class);
    }

    @Provides
    @Singleton
    public SmallRyeConfig provideSmallRyeConfig()
    {
        return new SmallRyeConfigBuilder().addDefaultInterceptors()
                .addDiscoveredInterceptors()
                .addDefaultSources()
                .addDiscoveredSources()
                .addDiscoveredConverters()
                .withMapping(AppConfig.class)
                .build();
    }

    @Provides
    @Singleton
    public AppConfig provideConfiguration(SmallRyeConfig config)
    {
        return config.getConfigMapping(AppConfig.class);
    }

    @Provides
    @Singleton
    public DataSource provideDataSource(AppConfig config)
    {
        var hikari = new HikariConfig();
        hikari.setJdbcUrl(config.dbUrl());
        hikari.setUsername(config.dbUsername());
        hikari.setPassword(config.dbPassword());
        hikari.setMaximumPoolSize(10);

        return new HikariDataSource(hikari);
    }

    @Provides
    @Singleton
    public DSLContext provideDsl(DataSource dataSource)
    {
        return DSL.using(dataSource, SQLDialect.POSTGRES);
    }

    @Provides
    @Singleton
    public Clock provideClock()
    {
        return Clock.systemUTC();
    }

    @Provides
    @Singleton
    public Javalin provideJavalin(AppRoutes routes, DataSource dataSource)
    {
        var javalin = Javalin.create(config -> {
            config.registerPlugin(
                    new OpenApiPlugin(openapi -> openapi.withDefinitionConfiguration((version, definition) -> {
                        definition.info(info -> info.title("Minimal API").version("1.0.0"));
                        definition.withApiKeyAuth("ApiKey", "X-API-Key");
                    })));
            config.registerPlugin(new SwaggerPlugin(swagger -> swagger.withTitle("Minimal API")));
            config.jsonMapper(new JavalinJackson().updateMapper(mapper -> {
                mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
                mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
            }));
            routes.register(config);
        });

        stopOnShutdown(javalin, dataSource);

        return javalin;
    }

    private static void stopOnShutdown(Javalin javalin, DataSource dataSource)
    {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            LoggerFactory.getLogger(AppModule.class).info("Server shutting down");

            try {
                javalin.stop();
            } finally {
                if (dataSource instanceof HikariDataSource pool) {
                    pool.close();
                }
            }
        }));
    }
}
