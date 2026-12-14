package com.babel.employee.constants;

public final class OpenApiConstants {

    public static final String API_TITLE = "Employee Management Service";
    public static final String API_DESCRIPTION =
            "REST API to create, query, update, search and delete employees. "
                    + "Dates use the dd-MM-yyyy format and every error returns a uniform ErrorResponse body.";
    public static final String API_VERSION = "1.0.0";

    public static final String CONTACT_NAME = "Abraham Hernández";
    public static final String CONTACT_URL = "https://github.com/abramhh/employee-management-service";

    public static final String EMPLOYEES_TAG = "Employees";
    public static final String EMPLOYEES_TAG_DESCRIPTION = "Employee management operations";

    private OpenApiConstants() {
        throw new UnsupportedOperationException("Constants class cannot be instantiated");
    }
}
