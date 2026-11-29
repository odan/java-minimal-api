package com.odan.infrastructure.exception;

public record ProblemDetails(String title, int status, String detail) {
}
