package com.babel.employee.filter;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.babel.employee.constants.LoggingConstants.CORRELATION_ID_HEADER;
import static com.babel.employee.constants.LoggingConstants.CORRELATION_ID_MDC_KEY;
import static com.babel.employee.constants.LoggingConstants.MASKED_VALUE;
import static com.babel.employee.constants.LoggingConstants.NOT_LOGGED_PATH_PREFIXES;
import static com.babel.employee.constants.LoggingConstants.SENSITIVE_HEADERS;
import static com.babel.employee.constants.LoggingConstants.VALID_CORRELATION_ID;

/**
 * Logs every API request and response and assigns a correlation id to it.
 *
 * <ul>
 *   <li>Reuses the client's {@code X-Correlation-Id} when it is valid, otherwise generates a UUID.</li>
 *   <li>Puts the id in the MDC so every log line of the request includes it, and returns it in the response.</li>
 *   <li>Logs the request headers, masking sensitive ones (Authorization, cookies, API keys).</li>
 *   <li>Logs the response status and duration, and always clears the MDC (threads are reused).</li>
 * </ul>
 * Runs first in the chain so the id is also present in security and error-handling logs.
 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestLoggingFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String correlationId = resolveCorrelationId(request);
        MDC.put(CORRELATION_ID_MDC_KEY, correlationId);
        response.setHeader(CORRELATION_ID_HEADER, correlationId);

        long start = System.nanoTime();
        log.info("Request {} {} headers={}", request.getMethod(), requestTarget(request), maskedHeaders(request));
        try {
            chain.doFilter(request, response);
        } finally {
            long durationMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
            log.info("Response {} {} status={} durationMs={}",
                    request.getMethod(), request.getRequestURI(), response.getStatus(), durationMs);
            MDC.remove(CORRELATION_ID_MDC_KEY);
        }
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return NOT_LOGGED_PATH_PREFIXES.stream().anyMatch(path::startsWith);
    }

    private static String resolveCorrelationId(HttpServletRequest request) {
        return Optional.ofNullable(request.getHeader(CORRELATION_ID_HEADER))
                .filter(id -> VALID_CORRELATION_ID.matcher(id).matches())
                .orElseGet(() -> UUID.randomUUID().toString());
    }

    private static String requestTarget(HttpServletRequest request) {
        String query = request.getQueryString();
        return query == null ? request.getRequestURI() : request.getRequestURI() + "?" + query;
    }

    private static Map<String, String> maskedHeaders(HttpServletRequest request) {
        return Collections.list(request.getHeaderNames()).stream()
                .collect(Collectors.toMap(
                        name -> name,
                        name -> SENSITIVE_HEADERS.contains(name.toLowerCase())
                                ? MASKED_VALUE
                                : String.join(",", Collections.list(request.getHeaders(name))),
                        (first, second) -> first,
                        () -> new TreeMap<>(String.CASE_INSENSITIVE_ORDER)));
    }
}
