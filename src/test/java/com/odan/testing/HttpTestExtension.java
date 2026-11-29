package com.odan.testing;

import static org.awaitility.Awaitility.await;

import com.google.inject.Guice;
import com.google.inject.util.Modules;
import com.odan.Main;
import com.odan.config.AppModule;
import com.odan.config.TestModule;
import io.javalin.Javalin;
import io.restassured.RestAssured;
import java.time.Duration;
import javax.sql.DataSource;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.testcontainers.containers.PostgreSQLContainer;

public final class HttpTestExtension implements BeforeAllCallback, BeforeEachCallback, AfterEachCallback
{

    public static final String API_KEY = "test-api-key";

    private static boolean started = false;

    private static PostgreSQLContainer<?> postgres;

    @Override
    public void beforeAll(ExtensionContext context)
    {
        if (started) {
            return;
        }

        postgres = new PostgreSQLContainer<>("postgres:16-alpine");
        postgres.start();

        System.setProperty("db.jdbc-url", postgres.getJdbcUrl());
        System.setProperty("db.username", postgres.getUsername());
        System.setProperty("db.password", postgres.getPassword());
        System.setProperty("api.key", API_KEY);

        var injector = Guice.createInjector(Modules.override(new AppModule()).with(new TestModule()));
        TestDatabase.bind(injector.getInstance(DataSource.class));

        var app = injector.getInstance(Main.class);
        var javalin = injector.getInstance(Javalin.class);

        app.start(injector);

        await().atMost(Duration.ofSeconds(10))
                .pollInterval(Duration.ofMillis(250))
                .until(() -> javalin.port() > 0);

        RestAssured.baseURI = "http://localhost";
        RestAssured.port = javalin.port();

        started = true;
    }

    @Override
    public void beforeEach(ExtensionContext context)
    {
        TestClock.reset();
    }

    @Override
    public void afterEach(ExtensionContext context)
    {
        TestClock.reset();
    }
}
