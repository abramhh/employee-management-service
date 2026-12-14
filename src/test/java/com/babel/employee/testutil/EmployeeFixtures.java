package com.babel.employee.testutil;

/**
 * Classpath locations of the employee JSON fixtures in {@code src/test/resources/json/employee}.
 */
public final class EmployeeFixtures {

    private static final String BASE = "json/employee/";
    private static final String REQUEST = BASE + "request/";
    private static final String RESPONSE = BASE + "response/";

    // Create (POST) - valid
    public static final String CREATE_VALID = REQUEST + "create-valid.json";

    // Create (POST) - invalid
    public static final String CREATE_EMPTY_LIST = REQUEST + "create-empty-list.json";
    public static final String CREATE_MISSING_FIRST_NAME = REQUEST + "create-missing-first-name.json";
    public static final String CREATE_INVALID_BIRTH_DATE = REQUEST + "create-invalid-birth-date.json";
    public static final String CREATE_INVALID_GENDER = REQUEST + "create-invalid-gender.json";
    public static final String CREATE_MALFORMED = REQUEST + "create-malformed.json";

    // Update (PUT)
    public static final String UPDATE_VALID = REQUEST + "update-valid.json";
    public static final String UPDATE_MISSING_VERSION = REQUEST + "update-missing-version.json";
    public static final String UPDATE_BLANK_FIRST_NAME = REQUEST + "update-blank-first-name.json";

    // Responses returned by the mocked service
    public static final String EMPLOYEE_RESPONSE = RESPONSE + "employee.json";
    public static final String EMPLOYEE_LIST_RESPONSE = RESPONSE + "employee-list.json";

    // Expected error bodies (without timestamp: compare in lenient mode)
    public static final String ERROR_CREATE_MISSING_FIRST_NAME = RESPONSE + "error-create-missing-first-name.json";

    private EmployeeFixtures() {
        throw new UnsupportedOperationException("Constants class cannot be instantiated");
    }
}
