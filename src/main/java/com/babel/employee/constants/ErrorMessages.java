package com.babel.employee.constants;

public final class ErrorMessages {

    public static final String EMPLOYEE_NOT_FOUND = "Employee with id %d not found";

    public static final String EMPLOYEE_VERSION_CONFLICT = "Employee %d was modified by another request (sent version %d, current version %d)";


    private ErrorMessages() {
        throw new UnsupportedOperationException("Constants class cannot be instantiated");
    }
}
