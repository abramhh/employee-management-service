package com.babel.employee.constants;

public final class ApiConstants {

    public static final String API_V1 = "/api/v1";
    public static final String EMPLOYEES_PATH = API_V1 + "/employees";

    public static final String ID_PATH = "/{id}";
    public static final String SEARCH_PATH = "/search";

    public static final String NAME_PARAM = "name";

    private ApiConstants() {
        throw new UnsupportedOperationException("Constants class cannot be instantiated");
    }
}
