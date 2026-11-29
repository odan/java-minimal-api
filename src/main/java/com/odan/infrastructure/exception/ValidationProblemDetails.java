package com.odan.infrastructure.exception;

import java.util.List;
import java.util.Map;

public record ValidationProblemDetails(
        String type,
        String title,
        int status,
        String instance,
        Map<String, List<String>> errors) {
}
