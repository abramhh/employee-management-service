package com.babel.employee.constants;

import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

public final class LoggingConstants {

    /** Header used to correlate all the log lines of a request; echoed back in the response. */
    public static final String CORRELATION_ID_HEADER = "X-Correlation-Id";

    /** MDC key referenced as {@code %X{correlationId}} in the log pattern. */
    public static final String CORRELATION_ID_MDC_KEY = "correlationId";

    /**
     * Accepted format for a client-provided correlation id. Anything else (e.g. CR/LF characters used
     * for log injection) is discarded and a new id is generated.
     */
    public static final Pattern VALID_CORRELATION_ID = Pattern.compile("^[A-Za-z0-9._-]{1,64}$");

    /** Headers whose values are never written to the logs (compared in lower case). */
    public static final Set<String> SENSITIVE_HEADERS =
            Set.of("authorization", "proxy-authorization", "cookie", "set-cookie", "x-api-key");

    public static final String MASKED_VALUE = "****";

    /** Paths not logged by the request filter (health checks and API documentation assets). */
    public static final List<String> NOT_LOGGED_PATH_PREFIXES =
            List.of("/actuator", "/swagger-ui", "/v3/api-docs", "/h2-console");

    private LoggingConstants() {
        throw new UnsupportedOperationException("Constants class cannot be instantiated");
    }
}
