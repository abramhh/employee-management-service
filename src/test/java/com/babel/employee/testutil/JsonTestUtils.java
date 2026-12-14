package com.babel.employee.testutil;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

/**
 * Loads JSON fixtures from {@code src/test/resources}.
 *
 * <p>Use the {@code ObjectMapper} injected by Spring so the same configuration as the application
 * (java.time support, date formats) is applied. Invalid fixtures (wrong date format, unknown enum value,
 * malformed JSON) cannot be mapped to objects: load them with {@link #readString(String)} and send
 * them as the raw request body.
 */
public final class JsonTestUtils {

    private JsonTestUtils() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    /**
     * Reads a fixture into an object, e.g. {@code readObject(mapper, path, EmployeeResponse.class)}.
     */
    public static <T> T readObject(ObjectMapper objectMapper, String path, Class<T> type) {
        try (InputStream json = open(path)) {
            return objectMapper.readValue(json, type);
        } catch (IOException ex) {
            throw new UncheckedIOException("Cannot read JSON fixture " + path, ex);
        }
    }

    /**
     * Reads a fixture into a generic type, e.g.
     * {@code readObject(mapper, path, new TypeReference<List<EmployeeRequest>>() {})}.
     */
    public static <T> T readObject(ObjectMapper objectMapper, String path, TypeReference<T> type) {
        try (InputStream json = open(path)) {
            return objectMapper.readValue(json, type);
        } catch (IOException ex) {
            throw new UncheckedIOException("Cannot read JSON fixture " + path, ex);
        }
    }

    /**
     * Reads a fixture as raw text, to send it unchanged as a request body.
     */
    public static String readString(String path) {
        try (InputStream json = open(path)) {
            return StreamUtils.copyToString(json, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new UncheckedIOException("Cannot read JSON fixture " + path, ex);
        }
    }

    private static InputStream open(String path) throws IOException {
        return new ClassPathResource(path).getInputStream();
    }
}
