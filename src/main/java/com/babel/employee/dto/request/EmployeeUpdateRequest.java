package com.babel.employee.dto.request;

import com.babel.employee.entity.enums.Gender;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Past;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.time.LocalDate;

import static com.babel.employee.constants.ValidationConstants.BIRTH_DATE_PAST;
import static com.babel.employee.constants.ValidationConstants.DATE_PATTERN;
import static com.babel.employee.constants.ValidationConstants.JOB_TITLE_MAX_LENGTH;
import static com.babel.employee.constants.ValidationConstants.JOB_TITLE_TOO_LONG;
import static com.babel.employee.constants.ValidationConstants.MUST_NOT_BE_BLANK;
import static com.babel.employee.constants.ValidationConstants.NAME_MAX_LENGTH;
import static com.babel.employee.constants.ValidationConstants.NAME_TOO_LONG;
import static com.babel.employee.constants.ValidationConstants.NOT_BLANK_IF_PRESENT_REGEX;
import static com.babel.employee.constants.ValidationConstants.VERSION_REQUIRED;

/**
 * Payload for partial updates: every field is optional and only non-null fields are applied.
 * Required fields may be omitted, but if sent they must not be blank.
 */
@Schema(description = "Partial update of an employee: only non-null fields are applied")
public record EmployeeUpdateRequest(

        @Schema(description = "First name", example = "John")
        @Pattern(regexp = NOT_BLANK_IF_PRESENT_REGEX, message = MUST_NOT_BE_BLANK)
        @Size(max = NAME_MAX_LENGTH, message = NAME_TOO_LONG)
        String firstName,

        @Schema(description = "Middle name (optional)", example = "Michael")
        @Size(max = NAME_MAX_LENGTH, message = NAME_TOO_LONG)
        String middleName,

        @Schema(description = "Paternal last name", example = "Doe")
        @Pattern(regexp = NOT_BLANK_IF_PRESENT_REGEX, message = MUST_NOT_BE_BLANK)
        @Size(max = NAME_MAX_LENGTH, message = NAME_TOO_LONG)
        String paternalLastName,

        @Schema(description = "Maternal last name (optional)", example = "Smith")
        @Size(max = NAME_MAX_LENGTH, message = NAME_TOO_LONG)
        String maternalLastName,

        @Schema(description = "Gender", example = "MALE")
        Gender gender,

        @Schema(type = "string", pattern = "^\\d{2}-\\d{2}-\\d{4}$", description = "Birth date (dd-MM-yyyy), must be in the past", example = "20-05-1990")
        @Past(message = BIRTH_DATE_PAST)
        @JsonFormat(pattern = DATE_PATTERN)
        LocalDate birthDate,

        @Schema(description = "Job title", example = "Backend Developer")
        @Pattern(regexp = NOT_BLANK_IF_PRESENT_REGEX, message = MUST_NOT_BE_BLANK)
        @Size(max = JOB_TITLE_MAX_LENGTH, message = JOB_TITLE_TOO_LONG)
        String jobTitle,

        @Schema(description = "Whether the employee is active", example = "true")
        Boolean active,

        @Schema(description = "Version returned by the last read. Required: a stale version is rejected with 409", example = "0")
        @NotNull(message = VERSION_REQUIRED)
        Long version
) {
}
