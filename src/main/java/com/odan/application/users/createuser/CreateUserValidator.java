package com.odan.application.users.createuser;

import static br.com.fluentvalidator.predicate.LogicalPredicate.not;
import static br.com.fluentvalidator.predicate.ObjectPredicate.nullValue;
import static br.com.fluentvalidator.predicate.StringPredicate.stringEmptyOrNull;
import static br.com.fluentvalidator.predicate.StringPredicate.stringSizeBetween;
import static br.com.fluentvalidator.predicate.StringPredicate.stringSizeGreaterThanOrEqual;
import static com.odan.infrastructure.validation.ValidationMessages.REQUIRED;

import br.com.fluentvalidator.AbstractValidator;
import com.google.inject.Inject;
import com.odan.infrastructure.validation.DatePredicate;
import com.odan.infrastructure.validation.EmailPredicate;
import java.time.Clock;

public final class CreateUserValidator extends AbstractValidator<CreateUserRequest>
{

    private final CreateUserRepository repository;

    private final Clock clock;

    @Inject
    public CreateUserValidator(CreateUserRepository repository, Clock clock)
    {
        this.repository = repository;
        this.clock = clock;
    }

    @Override
    public void rules()
    {
        ruleFor("username", request -> request.username)
                .must(not(stringEmptyOrNull()))
                .withMessage(REQUIRED)
                .critical()
                .must(username -> !username.contains(" "))
                .withMessage("Username must not contain spaces.")
                .critical()
                .must(stringSizeBetween(3, 45))
                .withMessage("Username must be between 3 and 45 characters.")
                .critical()
                .must(username -> !repository.existsUsername(username))
                .withMessage("Username already taken")
                .critical();

        ruleFor("email", request -> request.email)
                .must(not(stringEmptyOrNull()))
                .withMessage(REQUIRED)
                .critical()
                .must(EmailPredicate.isValid())
                .withMessage("E-Mail must be a valid email address.")
                .critical();

        ruleFor("password", request -> request.password)
                .must(not(stringEmptyOrNull()))
                .withMessage(REQUIRED)
                .critical()
                .must(stringSizeGreaterThanOrEqual(8))
                .withMessage("Password must be at least 8 characters long.")
                .critical();

        ruleFor("firstName", request -> request.firstName)
                .must(not(stringEmptyOrNull()))
                .withMessage(REQUIRED)
                .critical();

        ruleFor("lastName", request -> request.lastName)
                .must(not(stringEmptyOrNull()))
                .withMessage(REQUIRED)
                .critical();

        ruleFor("role", request -> request.role)
                .must(not(stringEmptyOrNull()))
                .withMessage(REQUIRED)
                .critical();

        ruleFor("dateOfBirth", request -> request.dateOfBirth)
                .must(birthDate -> DatePredicate.age(birthDate, clock) >= 18)
                .when(not(nullValue()))
                .withMessage("Must be over 18 years old")
                .critical();
    }

}
