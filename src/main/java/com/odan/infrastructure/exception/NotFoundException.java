package com.odan.infrastructure.exception;

public final class NotFoundException extends RuntimeException
{

    public NotFoundException(String detail)
    {
        super(detail);
    }
}
