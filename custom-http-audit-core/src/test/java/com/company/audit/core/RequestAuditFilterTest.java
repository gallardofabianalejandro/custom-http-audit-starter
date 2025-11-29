package com.company.audit.core;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Test suite for RequestAuditFilter using modern JUnit 5 features.
 */
class RequestAuditFilterTest {

    @Test
    void testDoFilter() throws Exception {
        // Given
        RequestAuditFilter filter = new RequestAuditFilter("test-service", false);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        FilterChain chain = mock(FilterChain.class);

        when(request.getRequestURI()).thenReturn("/test");
        when(request.getMethod()).thenReturn("GET");

        // When & Then - should not throw any exception
        assertDoesNotThrow(() -> filter.doFilter(request, response, chain));
        verify(chain).doFilter(request, response);
    }

    @Test
    void testFilterHandlesExceptions() throws Exception {
        // Given
        RequestAuditFilter filter = new RequestAuditFilter("test-service", false);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        FilterChain chain = mock(FilterChain.class);

        when(request.getRequestURI()).thenReturn("/test");
        when(request.getMethod()).thenReturn("GET");
        doThrow(new RuntimeException("Chain failure")).when(chain).doFilter(request, response);

        // When & Then - should propagate the exception
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> filter.doFilter(request, response, chain));
        assertEquals("Chain failure", exception.getMessage());
        verify(chain).doFilter(request, response);
    }

    @Test
    void testConfigurationRecord() {
        // Given
        var config = new RequestAuditFilter.AuditConfiguration("my-service", true);

        // When
        var filter = new RequestAuditFilter(config);

        // Then
        assertNotNull(filter);
        assertEquals("my-service", config.serviceName());
        assertTrue(config.includeHeaders());
    }

    @Test
    void testConfigurationDefaultsForBlankServiceName() {
        // Test various blank service names
        String[] blankNames = {"", "   ", "\t", "\n"};

        for (String blankName : blankNames) {
            var config = new RequestAuditFilter.AuditConfiguration(blankName, false);
            assertEquals("unknown", config.serviceName());
        }
    }

    @Test
    void testRequestContextExtraction() {
        // Given
        var request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/api/users");
        when(request.getMethod()).thenReturn("POST");
        when(request.getHeader("User-Agent")).thenReturn("TestBrowser/1.0");

        // When
        var contextWithHeaders = RequestAuditFilter.RequestContext.from(request, true);
        var contextWithoutHeaders = RequestAuditFilter.RequestContext.from(request, false);

        // Then
        assertEquals("/api/users", contextWithHeaders.path());
        assertEquals("POST", contextWithHeaders.method());
        assertEquals("TestBrowser/1.0", contextWithHeaders.userAgent());

        assertEquals("N/A", contextWithoutHeaders.userAgent());
    }

    @Test
    void testAuditTiming() throws Exception {
        // Given
        var timing = RequestAuditFilter.AuditTiming.start();

        // When - simulate some processing time
        Thread.sleep(10);
        var duration = timing.complete();

        // Then
        assertNotNull(duration);
        assertTrue(duration.toMillis() >= 10);
    }
}
