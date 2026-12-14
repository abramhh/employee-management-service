package com.babel.employee.dto.request;

import com.babel.employee.entity.enums.Gender;
import com.fasterxml.jackson.annotation.JsonFormat;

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
public record EmployeeUpdateRequest(

        @Pattern(regexp = NOT_BLANK_IF_PRESENT_REGEX, message = MUST_NOT_BE_BLANK)
        @Size(max = NAME_MAX_LENGTH, message = NAME_TOO_LONG)
        String firstName,

        @Size(max = NAME_MAX_LENGTH, message = NAME_TOO_LONG)
        String middleName,

        @Pattern(regexp = NOT_BLANK_IF_PRESENT_REGEX, message = MUST_NOT_BE_BLANK)
        @Size(max = NAME_MAX_LENGTH, message = NAME_TOO_LONG)
        String paternalLastName,

        @Size(max = NAME_MAX_LENGTH, message = NAME_TOO_LONG)
        String maternalLastName,

        Gender gender,

        @Past(message = BIRTH_DATE_PAST)
        @JsonFormat(pattern = DATE_PATTERN)
        LocalDate birthDate,

        @Pattern(regexp = NOT_BLANK_IF_PRESENT_REGEX, message = MUST_NOT_BE_BLANK)
        @Size(max = JOB_TITLE_MAX_LENGTH, message = JOB_TITLE_TOO_LONG)
        String jobTitle,

        Boolean active,

        @NotNull(message = VERSION_REQUIRED)
        Long version
) {
}
