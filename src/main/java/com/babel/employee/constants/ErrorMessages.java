package com.babel.employee.constants;

public final class ErrorMessages {

    public static final String EMPLOYEE_NOT_FOUND = "Employee with id %d not found";

    public static final String EMPLOYEE_VERSION_CONFLICT = "Employee %d was modified by another request (sent version %d, current version %d)";

    public static final String VALIDATION_FAILED = "Validation failed";
    public static final String MALFORMED_REQUEST_BODY = "Malformed request body";
    public static final String MISSING_PARAMETER = "Required parameter '%s' is missing";
    public static final String INVALID_PARAMETER_TYPE = "Parameter '%s' must be of type %s";
    public static final String CONCURRENT_MODIFICATION = "The resource was modified by another request, reload it and try again";
    public static final String DATA_INTEGRITY_VIOLATION = "The request conflicts with the current state of the data";
    public static final String UNEXPECTED_ERROR = "An unexpected error occurred";

    public static final String INVALID_FIELD_VALUE = "Invalid value";
    public static final String INVALID_DATE_FORMAT = "Must match the format " + ValidationConstants.DATE_PATTERN;
    public static final String INVALID_ENUM_VALUE = "Allowed values: %s";
    public static final String UNAUTHORIZED_REQUEST = "The request user is not authenticated";
    public static final String FORBIDDEN_REQUEST = "The user has no access to this operation";


    private ErrorMessages() {
        throw new UnsupportedOperationException("Constants class cannot be instantiated");
    }
}
