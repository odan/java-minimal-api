package com.odan.infrastructure.exception;

import br.com.fluentvalidator.context.ValidationResult;
import br.com.fluentvalidator.exception.ValidationException;

public final class InputValidationException extends ValidationException
{

    public InputValidationException(ValidationResult validationResult)
    {
        super(validationResult);
    }

}
