package com.babel.employee.constants;

public final class MetricConstants {

    public static final String EMPLOYEES_CREATED = "employees.created";
    public static final String EMPLOYEES_DELETED = "employees.deleted";

    private MetricConstants() {
        throw new UnsupportedOperationException("Constants class cannot be instantiated");
    }
}
