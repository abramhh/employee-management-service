package com.babel.employee.constants;

public final class SecurityConstants {

    public static final String ROLE_USER = "USER";
    public static final String ROLE_ADMIN = "ADMIN";

    public static final String[] SWAGGER_PATHS = {"/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**"};

    public static final String HEALTH_PATH = "/actuator/health";

    public static final String H2_CONSOLE_PATH = "/h2-console/**";

    private SecurityConstants() {
        throw new UnsupportedOperationException("Constants class cannot be instantiated");
    }
}
