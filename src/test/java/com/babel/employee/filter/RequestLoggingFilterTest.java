package com.babel.employee.filter;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.slf4j.MDC;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import javax.servlet.FilterChain;
import java.util.concurrent.atomic.AtomicReference;

import static com.babel.employee.constants.LoggingConstants.CORRELATION_ID_HEADER;
import static com.babel.employee.constants.LoggingConstants.CORRELATION_ID_MDC_KEY;
import static com.babel.employee.constants.LoggingConstants.MASKED_VALUE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(OutputCaptureExtension.class)
class RequestLoggingFilterTest {

    private static final String EMPLOYEES_URI = "/api/v1/employees";
    private static final String UUID_REGEX = "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}";

    private final RequestLoggingFilter filter = new RequestLoggingFilter();

    @Test
    @DisplayName("should generate a correlation id when the request has none")
    void shouldGenerateCorrelationId() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request(), response, (req, res) -> { });

        assertThat(response.getHeader(CORRELATION_ID_HEADER)).matches(UUID_REGEX);
    }

    @Test
    @DisplayName("should reuse a valid correlation id sent by the client")
    void shouldReuseValidCorrelationId() throws Exception {
        MockHttpServletRequest request = request();
        request.addHeader(CORRELATION_ID_HEADER, "client-id-123");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (req, res) -> { });

        assertThat(response.getHeader(CORRELATION_ID_HEADER)).isEqualTo("client-id-123");
    }

    @Test
    @DisplayName("should discard an invalid correlation id to prevent log injection")
    void shouldDiscardInvalidCorrelationId() throws Exception {
        MockHttpServletRequest request = request();
        request.addHeader(CORRELATION_ID_HEADER, "abc\r\nFAKE LOG LINE");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (req, res) -> { });

        assertThat(response.getHeader(CORRELATION_ID_HEADER)).matches(UUID_REGEX);
    }

    @Test
    @DisplayName("should expose the correlation id in the MDC during the request and clear it afterwards")
    void shouldManageMdc() throws Exception {
        AtomicReference<String> idDuringRequest = new AtomicReference<>();
        FilterChain chain = (req, res) -> idDuringRequest.set(MDC.get(CORRELATION_ID_MDC_KEY));
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request(), response, chain);

        assertThat(idDuringRequest.get()).isEqualTo(response.getHeader(CORRELATION_ID_HEADER));
        assertThat(MDC.get(CORRELATION_ID_MDC_KEY)).isNull();
    }

    @Test
    @DisplayName("should clear the MDC even when the request fails")
    void shouldClearMdcOnFailure() {
        FilterChain failingChain = (req, res) -> {
            throw new IllegalStateException("boom");
        };

        assertThatThrownBy(() -> filter.doFilter(request(), new MockHttpServletResponse(), failingChain))
                .isInstanceOf(IllegalStateException.class);
        assertThat(MDC.get(CORRELATION_ID_MDC_KEY)).isNull();
    }

    @Test
    @DisplayName("should log headers masking sensitive values")
    void shouldMaskSensitiveHeaders(CapturedOutput output) throws Exception {
        MockHttpServletRequest request = request();
        request.addHeader("Authorization", "Basic c2VjcmV0LXZhbHVl");
        request.addHeader("Cookie", "SESSION=secret-session");
        request.addHeader("Accept", "application/json");

        filter.doFilter(request, new MockHttpServletResponse(), (req, res) -> { });

        assertThat(output.getOut())
                .contains("Authorization=" + MASKED_VALUE)
                .contains("Cookie=" + MASKED_VALUE)
                .contains("Accept=application/json")
                .doesNotContain("c2VjcmV0LXZhbHVl")
                .doesNotContain("secret-session");
    }

    @Test
    @DisplayName("should log the response status")
    void shouldLogResponseStatus(CapturedOutput output) throws Exception {
        FilterChain chain = (req, res) -> ((MockHttpServletResponse) res).setStatus(404);

        filter.doFilter(request(), new MockHttpServletResponse(), chain);

        assertThat(output.getOut()).contains("Response GET " + EMPLOYEES_URI + " status=404");
    }

    @Test
    @DisplayName("should not log health check requests")
    void shouldSkipActuator(CapturedOutput output) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/actuator/health");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (req, res) -> { });

        assertThat(response.getHeader(CORRELATION_ID_HEADER)).isNull();
        assertThat(output.getOut()).doesNotContain("/actuator/health");
    }

    private static MockHttpServletRequest request() {
        return new MockHttpServletRequest("GET", EMPLOYEES_URI);
    }
}
