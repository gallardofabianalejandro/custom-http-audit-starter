package com.company.audit.core;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;

/**
 * Servlet filter that audits HTTP requests with structured logging and MDC context.
 * Uses modern Java features for clean, maintainable code.
 */
public class RequestAuditFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(RequestAuditFilter.class);
    private static final String AUDIT_LOG_TEMPLATE = """
        AUDIT | Service: {} | Path: {} | Method: {} | Time: {}ms | User-Agent: {}
        """;

    private final AuditConfiguration config;

    /**
     * Record for immutable audit configuration.
     */
    public record AuditConfiguration(
            String serviceName,
            boolean includeHeaders
    ) {
        public AuditConfiguration {
            if (serviceName == null || serviceName.trim().isEmpty()) {
                serviceName = "unknown";
            }
        }
    }

    /**
     * Record for request context data.
     */
    record RequestContext(
            String path,
            String method,
            String userAgent
    ) {
        static RequestContext from(HttpServletRequest request, boolean includeHeaders) {
            return new RequestContext(
                    request.getRequestURI(),
                    request.getMethod(),
                    includeHeaders ? request.getHeader("User-Agent") : "N/A"
            );
        }
    }

    /**
     * Simple timing utility for measuring request duration.
     */
    static final class AuditTiming {
        private final Instant start;

        private AuditTiming(Instant start) {
            this.start = start;
        }

        static AuditTiming start() {
            return new AuditTiming(Instant.now());
        }

        Duration complete() {
            return Duration.between(start, Instant.now());
        }
    }

    /**
     * Constructor using modern record-based configuration.
     */
    public RequestAuditFilter(String serviceName, boolean includeHeaders) {
        this.config = new AuditConfiguration(serviceName, includeHeaders);
    }

    /**
     * Constructor accepting configuration record directly.
     */
    public RequestAuditFilter(AuditConfiguration config) {
        this.config = config;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        var httpRequest = (HttpServletRequest) request;
        var context = RequestContext.from(httpRequest, config.includeHeaders());
        var timing = AuditTiming.start();

        // Set MDC context for distributed tracing
        setMdcContext(context);

        try {
            chain.doFilter(request, response);
        } finally {
            var completedTiming = timing.complete();
            logAuditInfo(context, completedTiming);
            MDC.clear();
        }
    }

    private void setMdcContext(RequestContext context) {
        MDC.put("service", config.serviceName());
        MDC.put("path", context.path());
        MDC.put("method", context.method());
    }

    private void logAuditInfo(RequestContext context, Duration duration) {
        log.info(AUDIT_LOG_TEMPLATE,
                config.serviceName(),
                context.path(),
                context.method(),
                duration.toMillis(),
                context.userAgent()
        );
    }

    // Empty implementations for other Filter lifecycle methods
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // No initialization needed
    }

    @Override
    public void destroy() {
        // No cleanup needed
    }
}
