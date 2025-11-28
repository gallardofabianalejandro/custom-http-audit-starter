package com.company.audit.core;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;

public class RequestAuditFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(RequestAuditFilter.class);
    private final String serviceName;
    private final boolean includeHeaders;

    public RequestAuditFilter(String serviceName, boolean includeHeaders) {
        this.serviceName = serviceName;
        this.includeHeaders = includeHeaders;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        Instant start = Instant.now();
        HttpServletRequest req = (HttpServletRequest) request;

        // Add MDC context
        MDC.put("service", serviceName);
        MDC.put("path", req.getRequestURI());
        MDC.put("method", req.getMethod());

        try {
            chain.doFilter(request, response);
        } finally {
            Duration duration = Duration.between(start, Instant.now());

            // Structured log
            log.info("AUDIT | Service: {} | Path: {} | Method: {} | Time: {}ms | User-Agent: {}",
                    serviceName,
                    req.getRequestURI(),
                    req.getMethod(),
                    duration.toMillis(),
                    includeHeaders ? req.getHeader("User-Agent") : "N/A"
            );

            MDC.clear();
        }
    }
}
