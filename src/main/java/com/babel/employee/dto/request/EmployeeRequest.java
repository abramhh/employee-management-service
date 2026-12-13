package com.babel.employee.dto.request;

import com.babel.employee.entity.enums.Gender;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.validation.annotation.Validated;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Past;
import javax.validation.constraints.Size;
import java.time.LocalDate;

import static com.babel.employee.constants.ValidationConstants.BIRTH_DATE_PAST;
import static com.babel.employee.constants.ValidationConstants.BIRTH_DATE_REQUIRED;
import static com.babel.employee.constants.ValidationConstants.DATE_PATTERN;
import static com.babel.employee.constants.ValidationConstants.FIRST_NAME_REQUIRED;
import static com.babel.employee.constants.ValidationConstants.GENDER_REQUIRED;
import static com.babel.employee.constants.ValidationConstants.JOB_TITLE_MAX_LENGTH;
import static com.babel.employee.constants.ValidationConstants.JOB_TITLE_REQUIRED;
import static com.babel.employee.constants.ValidationConstants.JOB_TITLE_TOO_LONG;
import static com.babel.employee.constants.ValidationConstants.NAME_MAX_LENGTH;
import static com.babel.employee.constants.ValidationConstants.NAME_TOO_LONG;
import static com.babel.employee.constants.ValidationConstants.PATERNAL_LAST_NAME_REQUIRED;

/**
 * Payload to create an employee. Server-managed fields (id, age, registrationDate) are intentionally
 * absent so clients cannot set them (mass-assignment protection). Age is derived from birthDate.
 */
@Validated
public record EmployeeRequest(

        @NotBlank(message = FIRST_NAME_REQUIRED)
        @Size(max = NAME_MAX_LENGTH, message = NAME_TOO_LONG)
        String firstName,

        @Size(max = NAME_MAX_LENGTH, message = NAME_TOO_LONG)
        String middleName,

        @NotBlank(message = PATERNAL_LAST_NAME_REQUIRED)
        @Size(max = NAME_MAX_LENGTH, message = NAME_TOO_LONG)
        String paternalLastName,

        @Size(max = NAME_MAX_LENGTH, message = NAME_TOO_LONG)
        String maternalLastName,

        @NotNull(message = GENDER_REQUIRED)
        Gender gender,

        @NotNull(message = BIRTH_DATE_REQUIRED)
        @Past(message = BIRTH_DATE_PAST)
        @JsonFormat(pattern = DATE_PATTERN)
        LocalDate birthDate,

        @NotBlank(message = JOB_TITLE_REQUIRED)
        @Size(max = JOB_TITLE_MAX_LENGTH, message = JOB_TITLE_TOO_LONG)
        String jobTitle,

        Boolean active
) {
}
