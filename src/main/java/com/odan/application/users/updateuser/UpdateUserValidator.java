package com.odan.application.users.updateuser;

import static br.com.fluentvalidator.predicate.ComparablePredicate.greaterThan;
import static br.com.fluentvalidator.predicate.LogicalPredicate.not;
import static br.com.fluentvalidator.predicate.ObjectPredicate.nullValue;
import static com.odan.infrastructure.validation.ValidationMessages.MUST_BE_POSITIVE_NUMBER;
import static com.odan.infrastructure.validation.ValidationMessages.REQUIRED;

import br.com.fluentvalidator.AbstractValidator;
import br.com.fluentvalidator.context.ValidationResult;
import com.google.inject.Inject;
import com.odan.infrastructure.validation.DatePredicate;
import java.time.Clock;

public final class UpdateUserValidator extends AbstractValidator<UpdateUserValidator.CheckedUpdate>
{

    private final Clock clock;

    @Inject
    public UpdateUserValidator(Clock clock)
    {
        this.clock = clock;
    }

    public ValidationResult validate(long id, UpdateUserRequest request)
    {
        return super.validate(new CheckedUpdate(id, request));
    }

    @Override
    public void rules()
    {
        ruleFor("id", update -> update.id)
                .must(greaterThan(0L))
                .withMessage(MUST_BE_POSITIVE_NUMBER)
                .critical();

        ruleFor("firstName", update -> update.request.firstName)
                .must(name -> !name.isBlank())
                .when(not(nullValue()))
                .withMessage(REQUIRED)
                .critical();

        ruleFor("lastName", update -> update.request.lastName)
                .must(name -> !name.isBlank())
                .when(not(nullValue()))
                .withMessage(REQUIRED)
                .critical();

        ruleFor("dateOfBirth", update -> update.request.dateOfBirth)
                .must(birthDate -> DatePredicate.age(birthDate, clock) >= 18)
                .when(not(nullValue()))
                .withMessage("Must be over 18 years old")
                .critical();
    }

    static final class CheckedUpdate
    {

        private final Long id;

        private final UpdateUserRequest request;

        private CheckedUpdate(long id, UpdateUserRequest request)
        {
            this.id = id;
            this.request = request;
        }

    }

}
