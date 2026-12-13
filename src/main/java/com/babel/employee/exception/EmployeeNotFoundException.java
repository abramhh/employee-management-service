package com.babel.employee.exception;

import lombok.Getter;

import static com.babel.employee.constants.ErrorMessages.EMPLOYEE_NOT_FOUND;

@Getter
public class EmployeeNotFoundException extends RuntimeException {

    private final Long employeeId;

    public EmployeeNotFoundException(Long employeeId) {
        super(String.format(EMPLOYEE_NOT_FOUND, employeeId));
        this.employeeId = employeeId;
    }
}
