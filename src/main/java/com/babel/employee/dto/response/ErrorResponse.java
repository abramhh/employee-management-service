package com.babel.employee.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static com.babel.employee.constants.ValidationConstants.DATE_TIME_PATTERN;

/**
 * Uniform error body returned by every error response of the API.
 *
 * @param timestamp   when the error occurred (UTC)
 * @param status      HTTP status code
 * @param error       HTTP reason phrase (e.g. "Bad Request")
 * @param message     human-readable description of the error
 * @param path        request path that produced the error
 * @param fieldErrors per-field validation errors; omitted from the JSON when empty
 */
@Builder
public record ErrorResponse(

        @JsonFormat(pattern = DATE_TIME_PATTERN)
        LocalDateTime timestamp,

        int status,
        String error,
        String message,
        String path,

        @JsonInclude(JsonInclude.Include.NON_EMPTY)
        List<FieldErrorDetail> fieldErrors
) {

    public ErrorResponse {
        fieldErrors = fieldErrors == null ? List.of() : List.copyOf(fieldErrors);
    }

    public static ErrorResponse of(HttpStatus status, String message, String path) {
        return of(status, message, path, List.of());
    }

    public static ErrorResponse of(HttpStatus status, String message, String path,
                                   List<FieldErrorDetail> fieldErrors) {
        return new ErrorResponse(
                LocalDateTime.now(ZoneOffset.UTC),
                status.value(),
                status.getReasonPhrase(),
                message,
                path,
                fieldErrors);
    }

    /**
     * A single validation error.
     *
     * @param field   name or path of the invalid field (e.g. "employees[0].firstName")
     * @param message validation message
     */
    public record FieldErrorDetail(String field, String message) {
    }
}
