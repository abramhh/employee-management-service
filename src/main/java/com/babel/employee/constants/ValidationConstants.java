package com.babel.employee.constants;

public final class ValidationConstants {

    public static final String DATE_PATTERN = "dd-MM-yyyy";
    public static final String DATE_TIME_PATTERN = "dd-MM-yyyy HH:mm:ss";

    public static final int NAME_MAX_LENGTH = PersistenceConstants.NAME_MAX_LENGTH;
    public static final int JOB_TITLE_MAX_LENGTH = PersistenceConstants.JOB_TITLE_MAX_LENGTH;

    /** Rejects blank strings while still allowing null (used for optional fields on partial updates). */
    public static final String NOT_BLANK_IF_PRESENT_REGEX = ".*\\S.*";

    public static final String FIRST_NAME_REQUIRED = "First name is required";
    public static final String PATERNAL_LAST_NAME_REQUIRED = "Paternal last name is required";
    public static final String GENDER_REQUIRED = "Gender is required";
    public static final String BIRTH_DATE_REQUIRED = "Birth date is required";
    public static final String JOB_TITLE_REQUIRED = "Job title is required";

    public static final String NAME_TOO_LONG = "Must not exceed " + NAME_MAX_LENGTH + " characters";
    public static final String JOB_TITLE_TOO_LONG = "Must not exceed " + JOB_TITLE_MAX_LENGTH + " characters";
    public static final String BIRTH_DATE_PAST = "Birth date must be in the past";
    public static final String MUST_NOT_BE_BLANK = "Must not be blank";

    public static final int MAX_EMPLOYEES_PER_REQUEST = 100;
    public static final String EMPLOYEES_REQUIRED = "At least one employee is required";
    public static final String TOO_MANY_EMPLOYEES = "No more than " + MAX_EMPLOYEES_PER_REQUEST + " employees per request";
    public static final String SEARCH_NAME_REQUIRED = "Search name must not be blank";
    public static final String ID_MUST_BE_POSITIVE = "Id must be a positive number";
    public static final String VERSION_REQUIRED = "Version is required to update an employee";

    private ValidationConstants() {
        throw new UnsupportedOperationException("Constants class cannot be instantiated");
    }
}
