package com.babel.employee.constants;

public final class PersistenceConstants {

    public static final String EMPLOYEES_TABLE = "employees";

    public static final int NAME_MAX_LENGTH = 50;
    public static final int JOB_TITLE_MAX_LENGTH = 100;
    public static final int GENDER_MAX_LENGTH = 10;

    private PersistenceConstants() {
        throw new UnsupportedOperationException("Constants class cannot be instantiated");
    }
}
