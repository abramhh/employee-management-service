package com.babel.employee.constants;

public final class SecurityConstants {

    /** Role names without the "ROLE_" prefix: roles() and hasRole() add it. */
    public static final String ROLE_USER = "USER";
    public static final String ROLE_ADMIN = "ADMIN";

    /** API documentation (Swagger UI and the OpenAPI document). */
    public static final String[] SWAGGER_PATHS = {"/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**"};

    /** Health check used by Docker and load balancers. */
    public static final String HEALTH_PATH = "/actuator/health";

    /** H2 web console, only available in the default (local) profile. */
    public static final String H2_CONSOLE_PATH = "/h2-console/**";

    private SecurityConstants() {
        throw new UnsupportedOperationException("Constants class cannot be instantiated");
    }
}
