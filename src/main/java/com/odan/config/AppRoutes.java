package com.odan.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.google.inject.Inject;
import com.google.inject.Injector;
import com.odan.application.health.HealthHandler;
import com.odan.application.home.HomeHandler;
import com.odan.application.users.createuser.CreateUserHandler;
import com.odan.application.users.deleteuser.DeleteUserHandler;
import com.odan.application.users.findusers.FindUsersHandler;
import com.odan.application.users.getuser.GetUserHandler;
import com.odan.application.users.updateuser.UpdateUserHandler;
import com.odan.infrastructure.exception.HttpResponseExceptionHandler;
import com.odan.infrastructure.exception.InputValidationException;
import com.odan.infrastructure.exception.InputValidationExceptionHandler;
import com.odan.infrastructure.exception.InternalServerErrorHandler;
import com.odan.infrastructure.exception.JacksonValidationExceptionHandler;
import com.odan.infrastructure.exception.NotFoundErrorHandler;
import com.odan.infrastructure.exception.NotFoundException;
import com.odan.infrastructure.exception.NotFoundExceptionHandler;
import com.odan.infrastructure.exception.UnhandledExceptionHandler;
import com.odan.infrastructure.exception.ValidationExceptionHandler;
import com.odan.infrastructure.logging.HttpRequestLogging;
import com.odan.infrastructure.security.ApiKeyAuthenticator;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Handler;
import io.javalin.http.HttpResponseException;
import io.javalin.http.NotFoundResponse;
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
        routes.patch("/api/users/{id}", of(UpdateUserHandler.class));
        routes.delete("/api/users/{id}", of(DeleteUserHandler.class));

        routes.exception(JsonProcessingException.class, new JacksonValidationExceptionHandler());
        routes.exception(ValidationException.class, new ValidationExceptionHandler());
        routes.exception(InputValidationException.class, new InputValidationExceptionHandler());
        routes.exception(NotFoundException.class, new NotFoundExceptionHandler());
        routes.exception(NotFoundResponse.class, new NotFoundErrorHandler());
        routes.exception(HttpResponseException.class, new HttpResponseExceptionHandler());
        routes.exception(Exception.class, new UnhandledExceptionHandler());

        routes.error(500, new InternalServerErrorHandler());
    }

    private Handler of(Class<? extends Handler> clazz)
    {
        return ctx -> injector.getInstance(clazz).handle(ctx);
    }
}
