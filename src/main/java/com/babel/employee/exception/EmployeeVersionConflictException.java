package com.babel.employee.exception;

import lombok.Getter;

import static com.babel.employee.constants.ErrorMessages.*;

@Getter
public class EmployeeVersionConflictException extends RuntimeException {

    private final Long id;
    private final Long sentVersion;
    private final Long currentVersion;


    public EmployeeVersionConflictException(Long sentVersion, Long currentVersion,  Long id) {
        super(String.format(EMPLOYEE_VERSION_CONFLICT, id, sentVersion, currentVersion));
        this.id = id;
        this.sentVersion = sentVersion;
        this.currentVersion = currentVersion;
    }
}
