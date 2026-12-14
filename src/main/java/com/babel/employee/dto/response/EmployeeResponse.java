package com.babel.employee.dto.response;

import com.babel.employee.entity.enums.Gender;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static com.babel.employee.constants.ValidationConstants.DATE_PATTERN;
import static com.babel.employee.constants.ValidationConstants.DATE_TIME_PATTERN;

public record EmployeeResponse(

        Long id,
        String firstName,
        String middleName,
        String paternalLastName,
        String maternalLastName,
        Integer age,
        Gender gender,

        @JsonFormat(pattern = DATE_PATTERN)
        LocalDate birthDate,

        String jobTitle,

        @JsonFormat(pattern = DATE_TIME_PATTERN)
        LocalDateTime registrationDate,

        Boolean active,

        Long version
) {
}
