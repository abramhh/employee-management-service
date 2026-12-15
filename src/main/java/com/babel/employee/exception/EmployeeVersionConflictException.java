package com.babel.employee.exception;

import lombok.Getter;

import static com.babel.employee.constants.ErrorMessages.EMPLOYEE_VERSION_CONFLICT;

@Getter
public class EmployeeVersionConflictException extends RuntimeException {

    private final Long employeeId;
    private final Long sentVersion;
    private final Long currentVersion;

    public EmployeeVersionConflictException(Long employeeId, Long sentVersion, Long currentVersion) {
        super(String.format(EMPLOYEE_VERSION_CONFLICT, employeeId, sentVersion, currentVersion));
        this.employeeId = employeeId;
        this.sentVersion = sentVersion;
        this.currentVersion = currentVersion;
    }
}
