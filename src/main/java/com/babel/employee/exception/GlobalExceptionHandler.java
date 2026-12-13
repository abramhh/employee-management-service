package com.babel.employee.exception;

import com.babel.employee.dto.response.ErrorResponse;
import com.babel.employee.dto.response.ErrorResponse.FieldErrorDetail;
import com.fasterxml.jackson.databind.JsonMappingException.Reference;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.TypeMismatchException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import javax.servlet.http.HttpServletRequest;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import static com.babel.employee.constants.ErrorMessages.CONCURRENT_MODIFICATION;
import static com.babel.employee.constants.ErrorMessages.DATA_INTEGRITY_VIOLATION;
import static com.babel.employee.constants.ErrorMessages.INVALID_DATE_FORMAT;
import static com.babel.employee.constants.ErrorMessages.INVALID_ENUM_VALUE;
import static com.babel.employee.constants.ErrorMessages.INVALID_FIELD_VALUE;
import static com.babel.employee.constants.ErrorMessages.INVALID_PARAMETER_TYPE;
import static com.babel.employee.constants.ErrorMessages.MALFORMED_REQUEST_BODY;
import static com.babel.employee.constants.ErrorMessages.MISSING_PARAMETER;
import static com.babel.employee.constants.ErrorMessages.UNEXPECTED_ERROR;
import static com.babel.employee.constants.ErrorMessages.VALIDATION_FAILED;

/**
 * Translates exceptions into HTTP responses with a uniform {@link ErrorResponse} body.
 *
 * <p>Extends {@link ResponseEntityExceptionHandler} so Spring MVC exceptions (405, 415, etc.) are already
 * handled; the overrides below customize the ones the API cares about. Messages returned to the client
 * never include stack traces, SQL or class names.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Comparator<FieldErrorDetail> BY_FIELD = Comparator.comparing(FieldErrorDetail::field);

    // ---------------------------------------------------------------------
    // 400 Bad Request - Spring MVC exceptions (overrides of the base class)
    // ---------------------------------------------------------------------

    /**
     * {@code @Valid} on a single {@code @RequestBody} object failed (e.g. PUT with a blank first name).
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatus status,
                                                                  WebRequest request) {
        String path = getPath(request);
        List<FieldErrorDetail> fieldErrors = ex.getFieldErrors().stream()
                .map(error -> new FieldErrorDetail(error.getField(), error.getDefaultMessage()))
                .sorted(BY_FIELD)
                .toList();

        log.warn("Validation failed on {}: {} invalid field(s)", path, fieldErrors.size());
        return buildResponse(HttpStatus.BAD_REQUEST, VALIDATION_FAILED, path, fieldErrors);
    }

    /**
     * The body could not be read: malformed JSON, missing body, a date not in dd-MM-yyyy,
     * an unknown gender value, or an object sent where a list is expected.
     * When the cause is a value with the wrong format, the offending field is reported.
     */
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatus status,
                                                                  WebRequest request) {
        String path = getPath(request);
        log.warn("Unreadable request body on {}: {}", path, ex.getMostSpecificCause().getMessage());

        if (ex.getCause() instanceof InvalidFormatException invalidFormat) {
            FieldErrorDetail fieldError = new FieldErrorDetail(
                    toFieldName(invalidFormat.getPath()), describeExpectedValue(invalidFormat.getTargetType()));
            return buildResponse(HttpStatus.BAD_REQUEST, MALFORMED_REQUEST_BODY, path, List.of(fieldError));
        }
        return buildResponse(HttpStatus.BAD_REQUEST, MALFORMED_REQUEST_BODY, path);
    }

    /**
     * A required query parameter is missing (e.g. /employees/search without {@code name}).
     */
    @Override
    protected ResponseEntity<Object> handleMissingServletRequestParameter(MissingServletRequestParameterException ex,
                                                                          HttpHeaders headers,
                                                                          HttpStatus status,
                                                                          WebRequest request) {
        String path = getPath(request);
        log.warn("Missing parameter '{}' on {}", ex.getParameterName(), path);
        return buildResponse(HttpStatus.BAD_REQUEST, String.format(MISSING_PARAMETER, ex.getParameterName()), path);
    }

    /**
     * A path variable or parameter has the wrong type (e.g. /employees/abc).
     * Covers MethodArgumentTypeMismatchException, which extends TypeMismatchException.
     */
    @Override
    protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException ex,
                                                        HttpHeaders headers,
                                                        HttpStatus status,
                                                        WebRequest request) {
        String path = getPath(request);
        String expectedType = ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "unknown";
        String parameterName = ex instanceof MethodArgumentTypeMismatchException mismatch
                ? mismatch.getName()
                : ex.getPropertyName();
        String message = String.format(INVALID_PARAMETER_TYPE, parameterName, expectedType);

        log.warn("Type mismatch on {}: {}", path, message);
        return buildResponse(HttpStatus.BAD_REQUEST, message, path);
    }

    // ---------------------------------------------------------------------
    // 400 Bad Request - method validation (@Validated on the controller)
    // ---------------------------------------------------------------------

    /**
     * Constraints on method parameters failed: list size, {@code List<@Valid EmployeeRequest>} elements,
     * blank search name, non-positive id.
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Object> handleConstraintViolation(ConstraintViolationException ex,
                                                            HttpServletRequest request) {
        String path = request.getRequestURI();
        List<FieldErrorDetail> fieldErrors = ex.getConstraintViolations().stream()
                .map(violation -> new FieldErrorDetail(toFieldName(violation), violation.getMessage()))
                .sorted(BY_FIELD)
                .toList();

        log.warn("Validation failed on {}: {} invalid field(s)", path, fieldErrors.size());
        return buildResponse(HttpStatus.BAD_REQUEST, VALIDATION_FAILED, path, fieldErrors);
    }

    // ---------------------------------------------------------------------
    // 404 Not Found
    // ---------------------------------------------------------------------

    @ExceptionHandler(EmployeeNotFoundException.class)
    public ResponseEntity<Object> handleEmployeeNotFound(EmployeeNotFoundException ex,
                                                         HttpServletRequest request) {
        log.warn("Not found on {}: {}", request.getRequestURI(), ex.getMessage());
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage(), request.getRequestURI());
    }

    // ---------------------------------------------------------------------
    // 409 Conflict
    // ---------------------------------------------------------------------

    /**
     * The client sent a stale version (checked explicitly in the service).
     */
    @ExceptionHandler(EmployeeVersionConflictException.class)
    public ResponseEntity<Object> handleVersionConflict(EmployeeVersionConflictException ex,
                                                        HttpServletRequest request) {
        log.warn("Version conflict on {}: {}", request.getRequestURI(), ex.getMessage());
        return buildResponse(HttpStatus.CONFLICT, ex.getMessage(), request.getRequestURI());
    }

    /**
     * A concurrent update won the race between findById and flush (detected by Hibernate @Version).
     */
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<Object> handleOptimisticLockingFailure(ObjectOptimisticLockingFailureException ex,
                                                                 HttpServletRequest request) {
        log.warn("Concurrent modification on {}: {}", request.getRequestURI(), ex.getMessage());
        return buildResponse(HttpStatus.CONFLICT, CONCURRENT_MODIFICATION, request.getRequestURI());
    }

    /**
     * The database rejected the data (NOT NULL, length, future unique constraints).
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Object> handleDataIntegrityViolation(DataIntegrityViolationException ex,
                                                               HttpServletRequest request) {
        log.warn("Data integrity violation on {}: {}", request.getRequestURI(),
                ex.getMostSpecificCause().getMessage());
        return buildResponse(HttpStatus.CONFLICT, DATA_INTEGRITY_VIOLATION, request.getRequestURI());
    }

    // ---------------------------------------------------------------------
    // 500 Internal Server Error
    // ---------------------------------------------------------------------

    /**
     * Fallback for anything not handled above. The stack trace goes to the log, never to the client.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUnexpected(Exception ex, HttpServletRequest request) {
        log.error("Unexpected error on {}", request.getRequestURI(), ex);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, UNEXPECTED_ERROR, request.getRequestURI());
    }

    // ---------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------

    private static String getPath(WebRequest request) {
        return ((ServletWebRequest) request).getRequest().getRequestURI();
    }

    /**
     * Removes the controller method name from a method-validation path:
     * {@code createEmployees.employees[0].firstName} becomes {@code employees[0].firstName}.
     */
    private static String toFieldName(ConstraintViolation<?> violation) {
        String propertyPath = violation.getPropertyPath().toString();
        int firstSeparator = propertyPath.indexOf('.');
        return firstSeparator < 0 ? propertyPath : propertyPath.substring(firstSeparator + 1);
    }

    /**
     * Builds a field name from a Jackson reference chain: {@code [0].birthDate} for lists, {@code gender} for objects.
     */
    private static String toFieldName(List<Reference> references) {
        return references.stream()
                .map(reference -> reference.getFieldName() != null
                        ? "." + reference.getFieldName()
                        : "[" + reference.getIndex() + "]")
                .collect(Collectors.joining())
                .replaceFirst("^\\.", "");
    }

    private static String describeExpectedValue(Class<?> targetType) {
        if (LocalDate.class.equals(targetType) || LocalDateTime.class.equals(targetType)) {
            return INVALID_DATE_FORMAT;
        }
        if (targetType != null && targetType.isEnum()) {
            String allowedValues = Arrays.stream(targetType.getEnumConstants())
                    .map(Object::toString)
                    .collect(Collectors.joining(", "));
            return String.format(INVALID_ENUM_VALUE, allowedValues);
        }
        return INVALID_FIELD_VALUE;
    }

    private static ResponseEntity<Object> buildResponse(HttpStatus status, String message, String path) {
        return buildResponse(status, message, path, List.of());
    }

    private static ResponseEntity<Object> buildResponse(HttpStatus status, String message, String path,
                                                        List<FieldErrorDetail> fieldErrors) {
        return ResponseEntity.status(status).body(ErrorResponse.of(status, message, path, fieldErrors));
    }
}
