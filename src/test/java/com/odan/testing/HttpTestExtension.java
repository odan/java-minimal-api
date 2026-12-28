package com.odan.testing;

import static org.awaitility.Awaitility.await;

import com.google.inject.Guice;
import com.google.inject.util.Modules;
import com.odan.Main;
import com.odan.config.AppConfig;
import com.odan.config.AppModule;
import io.javalin.Javalin;
import io.restassured.RestAssured;
import io.smallrye.config.SmallRyeConfigBuilder;
import java.time.Clock;
import java.time.Duration;
import javax.sql.DataSource;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.testcontainers.postgresql.PostgreSQLContainer;

public final class HttpTestExtension implements BeforeAllCallback, BeforeEachCallback, AfterEachCallback
{

    public static final String API_KEY = "test-api-key";

    private static boolean started = false;

    private static PostgreSQLContainer postgres;

    @Override
    public void beforeAll(ExtensionContext context)
    {
        if (started) {
            return;
        }
        started = true;

        postgres = new PostgreSQLContainer("postgres:16-alpine");
        postgres.start();

        var config = new SmallRyeConfigBuilder()
                .withMapping(AppConfig.class)
                .withDefaultValue("smallrye.config.profile", "test")
                .withDefaultValue("app.name", "Minimal API (Test)")
                .withDefaultValue("server.http-port", "0")
                .withDefaultValue("db.url", postgres.getJdbcUrl())
                .withDefaultValue("db.username", postgres.getUsername())
                .withDefaultValue("db.password", postgres.getPassword())
                .withDefaultValue("api.key", API_KEY)
                .build()
                .getConfigMapping(AppConfig.class);

        var testModule = Modules.override(new AppModule()).with(binder -> {
            binder.bind(AppConfig.class).toInstance(config);
            binder.bind(Clock.class).toInstance(TestClock.clock());
        });

        var injector = Guice.createInjector(testModule);
        TestDatabase.bind(injector.getInstance(DataSource.class));

        var app = injector.getInstance(Main.class);
        var javalin = injector.getInstance(Javalin.class);

        app.start(injector);

        await().atMost(Duration.ofSeconds(10))
                .pollInterval(Duration.ofMillis(250))
                .until(() -> javalin.port() > 0);

        RestAssured.baseURI = "http://localhost";
        RestAssured.port = javalin.port();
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
