package com.odan.infrastructure.exception;

public record ProblemDetails(
        String type,
        String title,
        int status,
        String detail,
        String instance) {
}
