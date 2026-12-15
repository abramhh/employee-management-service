package com.babel.employee.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "Uniform error body returned by every error response")
public record ErrorResponse(

        @Schema(type = "string", description = "When the error occurred, in UTC (dd-MM-yyyy HH:mm:ss)", example = "13-12-2026 10:15:30")
        @JsonFormat(pattern = DATE_TIME_PATTERN)
        LocalDateTime timestamp,

        @Schema(description = "HTTP status code", example = "400")
        int status,
        @Schema(description = "HTTP reason phrase", example = "Bad Request")
        String error,
        @Schema(description = "Description of the error", example = "Validation failed")
        String message,
        @Schema(description = "Request path that produced the error", example = "/api/v1/employees")
        String path,

        @Schema(description = "Per-field validation errors; omitted when empty")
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
    public record FieldErrorDetail(
            @Schema(description = "Invalid field, including the list index when it applies", example = "employees[0].firstName")
            String field,
            @Schema(description = "Validation message", example = "First name is required")
            String message) {
    }
}
