package com.company.audit.autoconfigure;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for HTTP audit functionality.
 * Uses Java Record for immutable configuration with Spring Boot binding.
 */
@ConfigurationProperties(prefix = "company.audit")
public record AuditProperties(

        /**
         * Enables or disables auditing globally.
         */
        boolean enabled,

        /**
         * Service name for logs. If not defined, uses 'unknown'.
         */
        String serviceName,

        /**
         * Whether to log sensitive headers.
         */
        boolean includeHeaders

) {

    public static final String UNKNOWN = "unknown";

    /**
     * Default constructor with sensible defaults for Spring Boot binding.
     */
    public AuditProperties() {
        this(true, UNKNOWN, false);
    }

    /**
     * Constructor for partial configuration (service name defaults).
     */
    public AuditProperties(boolean enabled, boolean includeHeaders) {
        this(enabled, UNKNOWN, includeHeaders);
    }

    /**
     * Factory method for enabled audit with custom service name.
     */
    public static AuditProperties enabled(String serviceName) {
        return new AuditProperties(true, serviceName, false);
    }

    /**
     * Factory method for disabled audit.
     */
    public static AuditProperties disabled() {
        return new AuditProperties(false, UNKNOWN, false);
    }
}
