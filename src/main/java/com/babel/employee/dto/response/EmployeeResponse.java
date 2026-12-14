package com.babel.employee.dto.response;

import com.babel.employee.entity.enums.Gender;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static com.babel.employee.constants.ValidationConstants.DATE_PATTERN;
import static com.babel.employee.constants.ValidationConstants.DATE_TIME_PATTERN;

@Schema(description = "Employee as returned by the API")
public record EmployeeResponse(

        @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Employee identifier", example = "1")
        Long id,
        @Schema(description = "First name", example = "John")
        String firstName,
        @Schema(description = "Middle name (optional)", example = "Michael")
        String middleName,
        @Schema(description = "Paternal last name", example = "Doe")
        String paternalLastName,
        @Schema(description = "Maternal last name (optional)", example = "Smith")
        String maternalLastName,
        @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Age in years, calculated from the birth date", example = "36")
        Integer age,
        @Schema(description = "Gender", example = "MALE")
        Gender gender,

        @Schema(type = "string", pattern = "^\\d{2}-\\d{2}-\\d{4}$", description = "Birth date (dd-MM-yyyy), must be in the past", example = "20-05-1990")
        @JsonFormat(pattern = DATE_PATTERN)
        LocalDate birthDate,

        @Schema(description = "Job title", example = "Backend Developer")
        String jobTitle,

        @Schema(accessMode = Schema.AccessMode.READ_ONLY, type = "string", description = "Registration timestamp in UTC (dd-MM-yyyy HH:mm:ss)", example = "13-12-2026 10:15:30")
        @JsonFormat(pattern = DATE_TIME_PATTERN)
        LocalDateTime registrationDate,

        @Schema(description = "Whether the employee is active", example = "true")
        Boolean active,

        @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Version used for optimistic locking; send it back when updating", example = "0")
        Long version
) {
}
