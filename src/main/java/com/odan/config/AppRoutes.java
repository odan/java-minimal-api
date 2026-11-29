package com.odan.config;

import com.google.inject.Inject;
import com.google.inject.Injector;
import com.odan.application.health.HealthHandler;
import com.odan.application.home.HomeHandler;
import com.odan.application.users.createuser.CreateUserHandler;
import com.odan.application.users.deleteuser.DeleteUserHandler;
import com.odan.application.users.findusers.FindUsersHandler;
import com.odan.application.users.getuser.GetUserHandler;
import com.odan.application.users.updateuser.UpdateUserHandler;
import com.odan.infrastructure.exception.ErrorExceptionHandler;
import com.odan.infrastructure.exception.NotFoundException;
import com.odan.infrastructure.exception.NotFoundExceptionHandler;
import com.odan.infrastructure.exception.ValidationExceptionHandler;
import com.odan.infrastructure.logging.HttpRequestLogging;
import com.odan.infrastructure.security.ApiKeyAuthenticator;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Handler;
import io.javalin.validation.ValidationException;

public final class AppRoutes
{

    private final Injector injector;

    @Inject
    public AppRoutes(Injector injector)
    {
        this.injector = injector;
    }

    public void register(JavalinConfig config)
    {
        config.requestLogger.http(
                (ctx, executionTimeMs) -> injector.getInstance(HttpRequestLogging.class)
                        .handle(ctx, executionTimeMs));

        var routes = config.routes;

        routes.before(ctx -> {
            var path = ctx.path();
            if ("/api".equals(path) || path.startsWith("/api/")) {
                injector.getInstance(ApiKeyAuthenticator.class).authenticate(ctx);
            }
        });

        routes.get("/", of(HomeHandler.class));
        routes.get("/health", of(HealthHandler.class));
        routes.get("/api/users", of(FindUsersHandler.class));
        routes.get("/api/users/{id}", of(GetUserHandler.class));
        routes.post("/api/users", of(CreateUserHandler.class));
        routes.put("/api/users/{id}", of(UpdateUserHandler.class));
        routes.delete("/api/users/{id}", of(DeleteUserHandler.class));

        routes.exception(ValidationException.class, (exception, ctx) -> {
            injector.getInstance(ValidationExceptionHandler.class).handle(exception, ctx);
        });

        routes.exception(NotFoundException.class, (exception, ctx) -> {
            ctx.attribute(NotFoundExceptionHandler.DETAIL, exception.getMessage());
            ctx.status(404);
        });

        routes.exception(Exception.class, (exception, ctx) -> {
            injector.getInstance(ErrorExceptionHandler.class).handle(exception, ctx);
        });

        routes.error(404, ctx -> injector.getInstance(NotFoundExceptionHandler.class).handle(ctx));
    }

    private Handler of(Class<? extends Handler> clazz)
    {
        return ctx -> injector.getInstance(clazz).handle(ctx);
    }
}
