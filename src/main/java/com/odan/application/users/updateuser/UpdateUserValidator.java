package com.odan.application.users.updateuser;

import com.google.inject.Inject;
import com.odan.application.util.validation.Emails;
import com.odan.application.util.validation.ValidationErrors;

public final class UpdateUserValidator
{

    private final UpdateUserRepository repository;

    @Inject
    public UpdateUserValidator(UpdateUserRepository repository)
    {
        this.repository = repository;
    }

    public void validate(int id, UpdateUserRequest request)
    {
        var errors = new ValidationErrors();
        if (request.username == null || request.username.isEmpty()) {
            errors.add("username", "Username is required.");
        }
        if (request.username != null && (request.username.length() < 3 || request.username.length() > 45)) {
            errors.add("username", "Username must be between 3 and 45 characters.");
        }
        if (request.email != null && !Emails.isValid(request.email)) {
            errors.add("email", "E-Mail must be a valid email address.");
        }
        errors.throwIfAny();

        var username = request.username == null ? "" : request.username.strip();
        if (!username.isBlank() && repository.existsUsername(username, id)) {
            errors.add("username", "Username already taken");
        }
        errors.throwIfAny();
    }
}
