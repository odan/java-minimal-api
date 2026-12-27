package com.odan.infrastructure.exception;

import br.com.fluentvalidator.context.ValidationResult;
import br.com.fluentvalidator.exception.ValidationException;

public final class InputValidationException extends ValidationException
{

    private final String message;

    public InputValidationException(String message, ValidationResult validationResult)
    {
        super(validationResult);
        this.message = message;
    }

    @Override
    public String getMessage()
    {
        return message;
    }

}
