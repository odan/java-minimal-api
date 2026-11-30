package com.odan.infrastructure.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import java.util.List;
import java.util.Map;

@JsonInclude(Include.NON_NULL)
public final class ProblemDetail
{
    public String type;
    public String title;
    public int status;
    public String detail;
    public String instance;
    public Map<String, List<String>> errors;

    public static ProblemDetail of(int status, String title, String detail)
    {
        var problemDetail = new ProblemDetail();
        problemDetail.type = "about:blank";
        problemDetail.title = title;
        problemDetail.status = status;
        problemDetail.detail = detail;

        return problemDetail;
    }

    public static ProblemDetail of(int status, String detail)
    {
        var title = switch (status) {
            case 400 -> "Bad Request";
            case 401 -> "Unauthorized";
            case 403 -> "Forbidden";
            case 404 -> "Not Found";
            case 405 -> "Method Not Allowed";
            case 409 -> "Conflict";
            case 422 -> "Unprocessable Entity";
            case 429 -> "Too Many Requests";
            case 502 -> "Bad Gateway";
            case 503 -> "Service Unavailable";
            case 504 -> "Gateway Timeout";
            default -> "Internal Server Error";
        };

        return of(status, title, detail);
    }
}
